package org.example.ivynotes.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.security.SecurityUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 接口限流切面（基于Redis） */
@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    private final StringRedisTemplate redisTemplate;

    public RateLimitAspect(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint point, RateLimit rateLimit) throws Throwable {
        Long userId = SecurityUtils.getCurrentUserId();
        String key = "rate:" + rateLimit.key() + ":" + (userId != null ? userId : "anonymous");

        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, rateLimit.seconds(), TimeUnit.SECONDS);
        }
        if (count != null && count > rateLimit.maxCount()) {
            log.warn("接口限流触发: key={}, count={}", key, count);
            throw new BusinessException(ErrorCode.TOO_MANY_REQUESTS);
        }
        return point.proceed();
    }
}

