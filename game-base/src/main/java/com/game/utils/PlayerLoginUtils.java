package com.game.utils;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoLoginException;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-03-04 17:05
 */
public class PlayerLoginUtils {

    /**
     * 代理账号状态校验
     *
     * @param agentInfo 代理信息
     */
    public static void verifyAgentStatus(AgentInfo agentInfo) {
        if (agentInfo.getLockFlag()) {
            //账号已被禁用
            throw new NoLoginException("Agent is Locked");
        }
        if (agentInfo.getAreaFlag()) {
            //账号已被禁用
            throw new NoLoginException("Agent account is locked!");
        }
    }

    /**
     * 玩家账号状态校验
     *
     * @param player 玩家
     */
    public static void verifyPlayerStatus(BrazilPlayerInfo player) {
        if (!StaticConstant.STATUS_NORMAL.equals(player.getLockFlag())) {
            //账号已被禁用
            throw new NoLoginException("Account is locked!");
        }
        if (!StaticConstant.DEL_FLAG_0.equals(player.getDelFlag())) {
            //账号已被删除
            throw new NoLoginException("Account is deleted!");
        }
    }

    public static String attachPlayerInfo(BrazilPlayerInfo player, RedisUtil redisUtil, BrazilPlayerInfoMapper brazilPlayerInfoMapper) {
        String token = UUID.randomUUID().toString();
        deleteUserCache(player.getVCustId(), player.getAgentId(), redisUtil);
        PlayerRedisEntity playerRedisEntity = new PlayerRedisEntity();
        playerRedisEntity.setAccountId(player.getAccountId());
        playerRedisEntity.setPlayerId(player.getId());
        playerRedisEntity.setVCustId(player.getVCustId());
        playerRedisEntity.setCustId(player.getCustId());
        playerRedisEntity.setLoginTime(LocalDateTime.now());
        playerRedisEntity.setIp(ThreadLocalUserData.getUserIp());
        playerRedisEntity.setAgent(ThreadLocalUserData.getAgent().getId().toString());
        playerRedisEntity.setAgentId(player.getAgentId());
        playerRedisEntity.setPlayerGroup(player.getPlayerGroup());
        playerRedisEntity.setCurrency(player.getCurrencyCode());
        playerRedisEntity.setToken(token);
        // 判断ip用户校验集合是否大于三个
        String key = StaticConstant.ONLINE_PLAYER_IP_RESTRICTIONS + ThreadLocalUserData.getAgent().getId() + ":" + ThreadLocalUserData.getUserIp();
        if (redisUtil.hasKey(key)) {
            Map<Object, Object> ipMap = redisUtil.hmget(key);
            if (ipMap.keySet().size() >= 3) {
                for (Object o : ipMap.keySet()) {
                    String custId = o.toString();
                    if (!redisUtil.hasKey(StaticConstant.PREFIX_ONLY_USER_TOKEN + custId)) {
                        redisUtil.hdel(key, custId);
                    }
                }
                if (redisUtil.getHashSize(key) >= 3) {
                    brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>().set(BrazilPlayerInfo::getLockFlag, 1).eq(BrazilPlayerInfo::getId, player.getId()));
                    throw new NoLoginException("player logon status is abnormal!");
                }
            }
        }
        redisUtil.hset(key, playerRedisEntity.getVCustId(), 1, JwtUtil.EXPIRE_TIME * 2 / 1000 * 24);
        // 玩家登录唯一校验key
        redisUtil.set(StaticConstant.PREFIX_ONLY_USER_TOKEN + playerRedisEntity.getAgentId() + ":" + player.getVCustId(), token);
        flushedLapseTime(token, playerRedisEntity, redisUtil);
        return token;
    }

    public static void flushedLapseTime(String token, PlayerRedisEntity playerRedisEntity, RedisUtil redisUtil) {
        playerRedisEntity.setLapseTime(LocalDateTime.now().plusSeconds(JwtUtil.EXPIRE_TIME * 2 / 1000));
        // 玩家登录key
        redisUtil.set(StaticConstant.PREFIX_USER_TOKEN + token, JSONObject.toJSONString(playerRedisEntity), JwtUtil.EXPIRE_TIME * 2 / 1000);
        // 玩家登录唯一校验key
        redisUtil.expire(StaticConstant.PREFIX_ONLY_USER_TOKEN + playerRedisEntity.getVCustId(), JwtUtil.EXPIRE_TIME * 2 / 1000);
        // 设置一个集合-用于获取在线用户数
        String nowdate = TimeUtils.getNowTime2();
        redisUtil.hset(StaticConstant.ONLINE_PLAYER_CACHE + nowdate + ":" + 0, playerRedisEntity.getVCustId(), 1, JwtUtil.EXPIRE_TIME * 2 * 24 / 1000);
        redisUtil.hset(StaticConstant.ONLINE_PLAYER_CACHE + nowdate + ":" + playerRedisEntity.getAgentId(), playerRedisEntity.getVCustId(), 1, JwtUtil.EXPIRE_TIME * 2 * 24 / 1000);
    }

    public static void flushedToekn(String vcustId, RedisUtil redisUtil) {
        if (!redisUtil.hasKey(StaticConstant.PREFIX_ONLY_USER_TOKEN + vcustId)) {
            return;
        }
        String token = redisUtil.get(StaticConstant.PREFIX_ONLY_USER_TOKEN + vcustId).toString();
        // 玩家登录唯一校验key
        redisUtil.expire(StaticConstant.PREFIX_ONLY_USER_TOKEN + vcustId, JwtUtil.EXPIRE_TIME * 2 / 1000);
        Object obj = redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
        if (obj == null) {
            return;
        }
        // 玩家登录key
        redisUtil.expire(StaticConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);
    }

    public static void deleteUserCache(String vCustId, Long agentId, RedisUtil redisUtil) {
        //获取用户token
        String token;
        String key = StaticConstant.PREFIX_ONLY_USER_TOKEN + agentId + ":" + vCustId;
        if (redisUtil.hasKey(key)) {
            token = redisUtil.get(key).toString();
            // 校验Token有效性
            // 用户退出逻辑
            if (StringUtils.isEmpty(token)) {
                //退出登录出错
                return;
            }
            String s = (String) redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
            if (s == null || s.isEmpty()) {
                return;
            }
            // 删除用户校验token
            redisUtil.del(StaticConstant.PREFIX_USER_TOKEN + token);
            // 清空登录用户唯一缓存
            redisUtil.del(StaticConstant.PREFIX_ONLY_USER_TOKEN + vCustId);
            // 删除在线用户
            PlayerRedisEntity playerRedisEntity = JSONObject.parseObject(s, PlayerRedisEntity.class);
            // 删除ip登录数量限制
            redisUtil.hdel(StaticConstant.ONLINE_PLAYER_IP_RESTRICTIONS + playerRedisEntity.getAgent() + ":" + playerRedisEntity.getIp(), playerRedisEntity.getVCustId());
        }
    }

}
