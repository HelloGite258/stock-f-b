package com.game.utils;

import com.game.err.NoLoginException;
import com.game.common.constant.StaticConstant;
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
            //账号已被禁用
            throw new NoLoginException("");
        }
    }

    /**
     * 玩家账号状态校验
     *
     * @param player 玩家
     */
    public static void verifyPlayerStatus(BrazilPlayerInfo player) {
        if (!player.getStatus().equals(StaticConstant.STATUS_NORMAL)) {
            //账号已被禁用
            throw new NoLoginException("");
        }
        if (!player.getDelFlag().equals(StaticConstant.DEL_FLAG_0)) {
            //账号已被删除
            throw new NoLoginException("");
        }
    }

    public static String attachPlayerInfo(BrazilPlayerInfo player, RedisUtil redisUtil) {
        String password = player.getPassword();
        String userName = player.getVCustId();
        String token = JwtUtil.sign(userName, password);
        onlyUser(player, redisUtil);
        redisUtil.set(StaticConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(StaticConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
        redisUtil.set(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId(), token);
        redisUtil.expire(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId(), JwtUtil.EXPIRE_TIME * 2 / 1000);
        //设置一个集合-用于获取在线用户数
        redisUtil.hset(StaticConstant.ONLINE_PLAYER_CACHE,player.getVCustId(),1,JwtUtil.EXPIRE_TIME * 2 / 1000);
        return token;
    }

    public static void onlyUser(BrazilPlayerInfo player, RedisUtil redisUtil) {
        //获取用户token
        String token = "";
        if (redisUtil.hasKey(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId())) {
            token = redisUtil.get(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId()).toString();
            //校验Token有效性
            //用户退出逻辑
            if (StringUtils.isEmpty(token)) {
                //退出登录出错
                return;
            }
            redisUtil.del(StaticConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
            redisUtil.hdel(StaticConstant.ONLINE_PLAYER_CACHE,player.getVCustId());
        }
    }

    public static void playerLoginOut(BrazilPlayerInfo player, RedisUtil redisUtil) {
        Object tokenObj = redisUtil.get(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
        if (tokenObj != null) {
            String token = tokenObj.toString();
            redisUtil.del(StaticConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(StaticConstant.PREFIX_ONLY_USER_TOKEN + player.getVCustId());
            redisUtil.hdel(StaticConstant.ONLINE_PLAYER_CACHE,player.getVCustId());
        }
    }

}
