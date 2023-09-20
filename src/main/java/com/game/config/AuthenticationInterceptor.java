package com.game.config;


import com.game.common.annotation.token.PassToken;
import com.game.err.NoAgentInfoException;
import com.game.err.NoLoginException;
import com.game.utils.EAD;
import org.jeecg.modules.brazil.agentDomainName.mapper.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * Token验证拦截器
 */
@Component
@Primary
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final Logger log = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    @Resource
    BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String origin = request.getHeader("Origin");
        //log.info("{} ----> {}", origin, request.getRequestURI());
        // 跨域
        response.setHeader("Access-Control-Allow-Origin", origin);
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Headers", "Origin,X-Requested-With,Content-Type,X-Access-Token,Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        if ("OPTIONS".equals(request.getMethod())) {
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
//        if (!origin.isEmpty()) {
//            AgentInfo agentInfo = brazilAgentGameDomainNameBaseMapper.queryAgentInfoByDomain(origin);
//            if (agentInfo == null) {
//                throw new NoAgentInfoException("agent info error!");
//            }
//            ThreadLocalUserData.setAgent(agentInfo);
//        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        //检查是否有passToken注释，有则跳过认证
        if (method.isAnnotationPresent(PassToken.class)) {
            PassToken passToken = method.getAnnotation(PassToken.class);
            if (passToken.required()) {
                return true;
            }
        }
        //检查token是否为空
        String token = request.getHeader("X-T");
        if (token == null) {
            throw new NoLoginException("Token is empty!");
        }
        return true;

    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {

    }

}
