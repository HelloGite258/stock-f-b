package com.hash.utils;

import com.hash.business.player.hashPlayer.HashPlayerEntity;
import com.hash.common.CommonConstant;
import com.hash.err.ServiceException;
import com.hash.util.redis.RedisUtil;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 17:05
 */
public class PlayerLoginUtils {

    /**
     * 玩家账号状态校验
     *
     * @param player
     */
    public static void verifyPlayerStatus(HashPlayerEntity player) {
        if (player == null) {
            throw new ServiceException("Player is not exists!");
        }
        if (!player.getStatus().equals(CommonConstant.STATUS_NORMAL)) {
            //账号已被禁用
            throw new ServiceException("The account has been disabled!");
        }
        if (!player.getDelFlag().equals(CommonConstant.DEL_FLAG_0)) {
            //账号已被删除
            throw new ServiceException("The account has been deleted!");
        }
    }

    public static String attachPlayerInfo(HashPlayerEntity player, RedisUtil redisUtil) {
        String password = player.getPassword();
        String userName = player.getAccount();
        String token = JwtUtil.sign(userName, password);
        onlyUser(player, redisUtil);
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
        redisUtil.set(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount(), token);
        redisUtil.expire(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount(), JwtUtil.EXPIRE_TIME * 2 / 1000);
        return token;
    }

    public static void onlyUser(HashPlayerEntity player, RedisUtil redisUtil) {
        //获取用户token
        String token = "";
        if (redisUtil.hasKey(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount())) {
            token = redisUtil.get(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount()).toString();
            //校验Token有效性
            //用户退出逻辑
            if (StringUtils.isEmpty(token)) {
                //退出登录出错
                throw new ServiceException("Login out is fail!");
            }
            String username = JwtUtil.getUsername(token);
            if (!player.getAccount().equals(username)) {
                //账号id不匹配
                throw new ServiceException("Account id is not match!");
            }
            redisUtil.del(CommonConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(CommonConstant.PREFIX_ONLY_USER_TOKEN + username);
        }
    }

    public static void playerLoginOut(HashPlayerEntity player, RedisUtil redisUtil) {
        Object tokenObj = redisUtil.get(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount());
        if (tokenObj != null) {
            String token = tokenObj.toString();
            redisUtil.del(CommonConstant.PREFIX_USER_TOKEN + token);
            //LL:清空登录用户唯一缓存
            redisUtil.del(CommonConstant.PREFIX_ONLY_USER_TOKEN + player.getAccount());
        }
    }

}
