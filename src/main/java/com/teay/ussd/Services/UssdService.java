package com.teay.ussd.Services;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class UssdService {
    private final StringRedisTemplate redisTemplate;

    public UssdService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String processInput(String sessionId,String phoneNumber, String text){
        String currentState = redisTemplate.opsForValue().get(sessionId);
        if(text == null || text.isEmpty()){
            redisTemplate.opsForValue().set(sessionId,"HOME");
            return "CON Welcome\n1. Create Account\n2Deposit\n3Withdraw\n4 Check Balance"; //[cite:18,19,20,21,22]
        }

        return "END Feature under construction";
    }
}
