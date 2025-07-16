package com.hmdp.utils;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import static java.time.LocalTime.now;

@Component
public class RedisIDWorker {
    private static final long BEGIN_TIMESTAMP = 1752703477;
    private static final int COUNT_BIT = 32;
    private   StringRedisTemplate stringRedisTemplate;

    public RedisIDWorker(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public long nextId(String keyPrefix){
        //时间戳
        LocalDateTime now = LocalDateTime.now();
        long nowSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timeStamp = nowSecond - BEGIN_TIMESTAMP;
        //序列号
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        long count  = stringRedisTemplate.opsForValue().increment("incr:" + keyPrefix + ":" + date);
        //拼接
        return timeStamp << COUNT_BIT | count ;
    }


    /*public static void main(String[] args){
        LocalDateTime time = LocalDateTime.now();
        long epochSecond = time.toEpochSecond(ZoneOffset.UTC);
        System.out.println(epochSecond);
    }*/
}


