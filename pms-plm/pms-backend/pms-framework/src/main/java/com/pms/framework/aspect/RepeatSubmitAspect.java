package com.pms.framework.aspect;

import com.pms.common.annotation.RepeatSubmit;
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
public class RepeatSubmitAspect {

    @Autowired
    private RedisUtils redisUtils;

    @Around("@annotation(repeatSubmit)")
    public Object around(ProceedingJoinPoint point, RepeatSubmit repeatSubmit) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return point.proceed();
        }
        HttpServletRequest request = attributes.getRequest();
        MethodSignature signature = (MethodSignature) point.getSignature();
        String key = Constants.REPEAT_SUBMIT_KEY_PREFIX
                + signature.getDeclaringTypeName() + "."
                + signature.getName() + ":"
                + IpUtils.getClientIp(request);
        boolean success = redisUtils.setIfAbsent(key, "1", repeatSubmit.interval(), TimeUnit.MILLISECONDS);
        if (!success) {
            log.warn("Repeat submit detected: {}", key);
            throw new RuntimeException(repeatSubmit.message());
        }
        return point.proceed();
    }
}