package com.oj_system.common.Util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 设置指定key的值
     * @param key
     * @param value
     * @param timeout
     * @param unit
     */
    public void set(String key, String value, long timeout, TimeUnit unit){
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 获取指定key的值
     * @param key
     * @return
     */
    public String get(String key) { return redisTemplate.opsForValue().get(key);}

    /**
     * 判断Redis中是否存在指定key
     * @param key
     * @return
     */
    public boolean hasKey(String key){
        Boolean hasKey = redisTemplate.hasKey(key);
        return hasKey !=null && hasKey;
    }

    /**
     * 获取某个键的剩余过期时间
     * @param key 要查询的键
     * @return 剩余过期时间，单位秒，如果键不存在，返回 -2；如果键存在且没有设置过期时间，返回 -1
     */
    public Long getExpire(String key){
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * 删除指定key
     * @param key
     */
    public void delete(String key){
        redisTemplate.delete(key);
    }
}
