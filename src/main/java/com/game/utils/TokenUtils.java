package com.game.utils;

import com.game.err.NoLoginException;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.enums.CommonAuthErrorCode;
import org.jeecg.common.exception.CommonAuthException;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.brazil.area.service.BrazilAgentGameDomainService;
import org.jeecg.modules.brazil.player.service.BrazilPlayerInfoService;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

import javax.servlet.http.HttpServletRequest;

/**
 * @author Yu
 * date 2023-03-04 21:17
 * Version 1.0
 * @ClassName TokenUtils
 * @Description TODO
 */
public class TokenUtils {

    public static String getPlayerAccountByToken(HttpServletRequest httpServletRequest){

        //获取token
        String token = TokenUtils.getTokenByRequest(httpServletRequest);
        if (StringUtils.isEmpty(token)){
            throw new NoLoginException("Token cannot be empty!");
        }
        //token校验
        /*boolean isVaild= TokenUtils.verifyToken(token,BrazilPlayerInfo,redisUtil);
        if(!isVaild){
            throw new ServiceException("Token is invalid!");
        }*/
        String playerAccount = TokenUtils.getUserName(token);
        return playerAccount;
    }

    /**
     * 获取 request 里传递的 token
     *
     * @param request
     * @return
     */
    public static String getTokenByRequest(HttpServletRequest request) {
        String token = request.getParameter("X-Access-Token");
        if (token == null) {
            token = request.getHeader("X-Access-Token");
        }
        if (token == null) {
            token = request.getHeader("Authorization");
        }
        return token;
    }


    /**
     * 验证Token
     */
    public static boolean verifyToken(String authToken, BrazilPlayerInfoService playerService, RedisUtil redisUtil) {

        if (StringUtils.isBlank(authToken)) {
            throw new NoLoginException("Token cannot be empty!");
        }
        // 解密获得username，用于和数据库进行对比
        String username = JwtUtil.getUsername(authToken);
        if (username == null) {
            throw new NoLoginException("Token is illegal and invalid!");
        }
        // 查询用户信息
        BrazilPlayerInfo playerInfo  = playerService.queryByVcustId(username);
        // 判断用户状态
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        // 校验token是否超时失效 & 或者账号密码是否错误
        if (!jwtTokenRefresh(authToken, username, playerInfo.getPassword(), redisUtil, playerInfo.getVCustId())) {
            throw new NoLoginException("Token is invalid, please log in again");
        }
        return true;
    }

    /**
     * 验证Token并获取玩家信息
     */
    public static BrazilPlayerInfo verifyTokenAndGetPlayerInfo(HttpServletRequest servletRequest, BrazilPlayerInfoService playerService,  RedisUtil redisUtil) {
        String authToken=TokenUtils.getTokenByRequest(servletRequest);
        if (StringUtils.isBlank(authToken)) {
            throw new NoLoginException("Token cannot be empty!");
        }
        // 解密获得username，用于和数据库进行对比
        String username = JwtUtil.getUsername(authToken);
        if (username == null) {
            throw new NoLoginException("Token is illegal and invalid!");
        }
        // 查询用户信息
        //根据账号获取玩家
        BrazilPlayerInfo playerInfo=playerService.queryByVcustId(username);
        if(playerInfo==null){
            throw new NoLoginException("Player is not exists!");
        }
        // 判断用户状态
        PlayerLoginUtils.verifyPlayerStatus(playerInfo);
        // 校验token是否超时失效 & 或者账号密码是否错误
        if (!jwtTokenRefresh(authToken, username, playerInfo.getPassword(), redisUtil, playerInfo.getVCustId())) {
            throw new NoLoginException("Token is invalid, please log in again");
        }
        return playerInfo;
    }


    /**
     * JWTToken刷新生命周期 （实现： 用户在线操作不掉线功能）
     * 1、登录成功后将用户的JWT生成的Token作为k、v存储到cache缓存里面(这时候k、v值一样)，缓存有效期设置为Jwt有效时间的2倍
     * 2、当该用户再次请求时，通过JWTFilter层层校验之后会进入到doGetAuthenticationInfo进行身份验证
     * 3、当该用户这次请求jwt生成的token值已经超时，但该token对应cache中的k还是存在，则表示该用户一直在操作只是JWT的token失效了，程序会给token对应的k映射的v值重新生成JWTToken并覆盖v值，该缓存生命周期重新计算
     * 4、当该用户这次请求jwt在生成的token值已经超时，并在cache中不存在对应的k，则表示该用户账户空闲超时，返回用户信息已失效，请重新登录。
     * 注意： 前端请求Header中设置Authorization保持不变，校验有效性以缓存中的token为准。
     *       用户过期时间 = Jwt有效时间 * 2。
     *
     * @param userName
     * @param passWord
     * @return
     */
    private static boolean jwtTokenRefresh(String token, String userName, String passWord, RedisUtil redisUtil, String accountId) {
        String cacheToken = String.valueOf(redisUtil.get(CommonConstant.PREFIX_ONLY_USER_TOKEN + accountId));
        if (StringUtils.isNotEmpty(cacheToken)) {
            if(!cacheToken.equals(token)){
                return false;
            }
            // 校验token有效性
            if (!JwtUtil.verify(cacheToken, userName, passWord)) {
//                String newAuthorization = JwtUtil.sign(userName, passWord);
                // 设置Toekn缓存有效时间
                redisUtil.expire(CommonConstant.PREFIX_ONLY_USER_TOKEN + accountId, JwtUtil.EXPIRE_TIME*2 / 1000);
                redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN  + cacheToken, JwtUtil.EXPIRE_TIME*2 / 1000);
                //设置一个集合-用于获取在线用户数
                redisUtil.hset(CommonConstant.ONLINE_PLAYER_CACHE,accountId,1,JwtUtil.EXPIRE_TIME * 2 / 1000);
            }
            return true;
        }
        return false;
    }


    public static String getUserName(String token){
        return JwtUtil.getUsername(token);
    }
}
