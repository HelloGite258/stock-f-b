package com.game.utils;

import com.game.err.NoLoginException;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.enums.CommonAuthErrorCode;
import org.jeecg.common.exception.CommonAuthException;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.modules.system.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 17:05
 */
public class PlayerLoginUtils {

    public static void verifyAgentStatus(AgentInfo agentInfo) {
        if (agentInfo.getLockFlag()) {
            //账号已被禁用
            throw new NoLoginException("");
        }
        if (agentInfo.getAreaFlag()) {
            //账号已被删除
            throw new NoLoginException("");
        }
    }

    /**
     * 玩家账号状态校验
     *
     * @param player
     */
    public static void verifyPlayerStatus(BrazilPlayerInfo player) {
        if (!player.getStatus().equals(CommonConstant.STATUS_NORMAL)) {
            //账号已被禁用
            throw new CommonAuthException(CommonAuthErrorCode.ERROR1002);
        }
        if (!player.getDelFlag().equals(CommonConstant.DEL_FLAG_0)) {
            //账号已被删除
            throw new CommonAuthException(CommonAuthErrorCode.ERROR1006);
        }
    }

    public static String attachPlayerInfo(BrazilPlayerInfo player, RedisUtil redisUtil) {
        String password = player.getPassword();
        String userName = player.getVCustId();
        String token = JwtUtil.sign(userName, password);
        onlyUser(player, redisUtil);
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
        redisUtil.set(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId(), token);
        redisUtil.expire(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId(), JwtUtil.EXPIRE_TIME * 2 / 1000);
        //设置一个集合-用于获取在线用户数
        redisUtil.hset(CommonConstant.ONLINE_PLAYER_CACHE,player.getVCustId(),1,JwtUtil.EXPIRE_TIME * 2 / 1000);
        return token;
    }

    public static void onlyUser(BrazilPlayerInfo player, RedisUtil redisUtil) {
        //获取用户token
        String token = "";
        if (redisUtil.hasKey(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId())) {
            token = redisUtil.get(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId()).toString();
            //校验Token有效性
            //用户退出逻辑
            if (StringUtils.isEmpty(token)) {
                //退出登录出错
                return;
            }
            redisUtil.del(CommonConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
        }
    }

    public static void playerLoginOut(BrazilPlayerInfo player, RedisUtil redisUtil) {
        Object tokenObj = redisUtil.get(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
        if (tokenObj != null) {
            String token = tokenObj.toString();
            redisUtil.del(CommonConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
        }
    }

}
