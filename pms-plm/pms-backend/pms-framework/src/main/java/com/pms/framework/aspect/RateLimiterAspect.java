package com.pms.framework.aspect;

import com.pms.common.annotation.RateLimiter;
import com.pms.common.constant.Constants;
import com.pms.common.utils.IpUtils;
import com.pms.common.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
public class RateLimiterAspect {

    @Autowired
    private RedisUtils redisUtils;

    @Around("@annotation(rateLimiter)")
    public Object around(ProceedingJoinPoint point, RateLimiter rateLimiter) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return point.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        String key = buildKey(rateLimiter, point, request);
        long current = redisUtils.incr(key, 1);
        if (current == 1) {
            redisUtils.expire(key, rateLimiter.time(), TimeUnit.SECONDS);
        }
        if (current > rateLimiter.count()) {
            log.warn("Rate limit exceeded for key: {}", key);
            throw new RuntimeException("访问过于频繁，请稍后再试");
        }
        return point.proceed();
    }

    private String buildKey(RateLimiter rateLimiter, ProceedingJoinPoint point, HttpServletRequest request) {
        StringBuilder key = new StringBuilder(Constants.RATE_LIMIT_KEY_PREFIX);
        if (rateLimiter.key() != null && !rateLimiter.key().isEmpty()) {
            key.append(rateLimiter.key());
        } else {
            MethodSignature signature = (MethodSignature) point.getSignature();
            key.append(signature.getDeclaringTypeName()).append(".").append(signature.getName());
        }
        if (rateLimiter.limitType() == RateLimiter.LimitType.IP) {
            key.append(":").append(IpUtils.getClientIp(request));
        }
        return key.toString();
    }
}