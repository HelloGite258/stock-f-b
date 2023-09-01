package com.hash.utils;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class JedisUtil {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;


    /**
     * 存储REDIS队列 顺序存储
     *
     * @param key   字节类型
     * @param value 字节类型
     */
    public boolean lPush(String key, Object value) {
        try {
            redisTemplate.opsForList().leftPush(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Object rPop(String key) {
        return redisTemplate.opsForList().rightPop(key, 1, TimeUnit.SECONDS);
    }

}
