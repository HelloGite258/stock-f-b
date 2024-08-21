package com.game.config;


import com.alibaba.fastjson.JSONObject;
import com.game.business.webConfig.dto.out.MaintainConfigOutDto;
import com.game.common.annotation.token.PassToken;
import com.game.common.constant.StaticConstant;
import com.game.enums.ServiceErrorCode;
import com.game.err.NoLoginException;
import com.game.err.ServiceBaseException;
import com.game.utils.IpUtils;
import com.game.utils.PlayerLoginUtils;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.config.BrazilMaintainConfigService;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Token验证拦截器
 */
@Component
@Primary
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Resource
    BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;
    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private BrazilMaintainConfigService brazilMaintainConfigService;

    @Resource
    RedisUtil redisUtil;
    @Value("${spring.profiles.active}")
    String active;

    private static final Map<String, String> releaseUrl = new HashMap<String, String>() {{
        put("/doc.html", "");
        put("/error", "");
    }};

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, @NotNull Object handler) {
        String origin = request.getHeader("Origin");
        String ip = IpUtils.getIpAddr(request);
        ThreadLocalUserData.setUserIp(ip);
        // TODO 校验IP正确性
        // 跨域
        response.setHeader("Access-Control-Allow-Origin", origin);
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Headers", "Origin,X-Requested-With,Content-Type,X-T,Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        log.info("origin:{} ----> url:{} -- ip:{} -- getIP:{}", origin, request.getRequestURI(), ip,ThreadLocalUserData.getUserIp());
        if ("OPTIONS".equals(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }
        if (releaseUrl.containsKey(request.getRequestURI())) {
            return true;
        }
//        MultiReadHttpServletRequestWrapper requestWrapper = new MultiReadHttpServletRequestWrapper(request);
//        if (requestWrapper.getBody()!=null && !requestWrapper.getBody().isEmpty()) {
//            requestWrapper.setBody(EAD.decrypt(requestWrapper.getBody()));
//        }
        // 如果不是映射到方法直接通过
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        //维护信息查询
        final  String maintainCacheKey="FB:MAINTAIN";
        Object object=redisUtil.get(maintainCacheKey);
        if(object!=null){
            MaintainConfigOutDto data=JSONObject.parseObject(object.toString(),MaintainConfigOutDto.class);
            if(data!=null&&data.getIsMaintain()){
                throw new ServiceBaseException(ServiceErrorCode.ERROR999);
            }
        }
        if (origin != null && !origin.isEmpty()) {
            AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(origin);
            if (agentInfo == null) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
            }
            ThreadLocalUserData.setAgent(agentInfo);
        } else {
            if (StringUtils.isNotBlank(active) && "dev".equals(active)) {
                AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain("http://127.0.0.1:801");
                if (agentInfo == null) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
                }
                ThreadLocalUserData.setAgent(agentInfo);
            }
            if (StringUtils.isNotBlank(active) && "test".equals(active)) {
                AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain("https://test.lmybet777.com");
                if (agentInfo == null) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
                }
                ThreadLocalUserData.setAgent(agentInfo);
            }
        }
        ThreadLocalUserData.setOrigin(origin);
        String token = request.getHeader("X-T");
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        //检查是否有passToken注释，有则跳过认证
        if (method.isAnnotationPresent(PassToken.class) ) {
            PassToken passToken = method.getAnnotation(PassToken.class);
            if (passToken.required()) {
                //如果token不为空则进行相应的处理
                try {
                    if(StringUtils.isNotBlank(token)){
                        //校验token时，登录用户相关的操作
                        this.userOperate(token);
                    }
                }catch (Exception e){
                    log.error(e.getMessage(),e);
                }
                return true;
            }
        }
        //校验token时，登录用户相关的操作
        this.userOperate(token);
        return true;
    }

    /**
     * 校验token时，登录用户相关的操作
     */
    private void userOperate(String token){
        //检查token是否为空
        if (StringUtils.isEmpty(token)) {
            throw new NoLoginException("Not Login!");
        }
        String userStr = (String) redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
        if (StringUtils.isBlank(userStr)) {
            throw new NoLoginException("Login invalid!");
        }
        PlayerRedisEntity playerRedisEntity = JSONObject.parseObject(userStr, PlayerRedisEntity.class);
        // 校验操作时间
        if (LocalDateTime.now().isAfter(playerRedisEntity.getLapseTime())) {
            // 将token失效 从redis删除
            PlayerLoginUtils.deleteUserCache(playerRedisEntity.getVCustId(), playerRedisEntity.getAgentId(), redisUtil);
            throw new NoLoginException("Login time expires!");
        }
        //玩家账号状态校验
        QueryPlayerPageListOutDto playerInfo = brazilPlayerInfoMapper.queryBytId(playerRedisEntity.getPlayerId());
        if (playerInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        playerRedisEntity.setPlayerInfo(playerInfo);
//        // 校验登录ip与操作ip是否一致
//        if (!Objects.equals(playerRedisEntity.getIp(), ip)) {
//            // 将token失效 从redis删除
//            PlayerLoginUtils.deleteUserCache(playerRedisEntity.getVCustId(), playerRedisEntity.getAgentId(), redisUtil);
//            throw new NoLoginException("Login expires!");
//        }
        // 刷新token
        PlayerLoginUtils.flushedLapseTime(token, playerRedisEntity, redisUtil);
        ThreadLocalUserData.setUser(playerRedisEntity);
    }

    @Override
    public void postHandle(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, ModelAndView modelAndView) {
    }

    @Override
    public void afterCompletion(@NotNull HttpServletRequest request, @NotNull HttpServletResponse response, @NotNull Object handler, Exception ex) {
        ThreadLocalUserData.remove();
    }

}
