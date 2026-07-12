package com.pms.framework.aspect;

import com.pms.common.annotation.Log;
import com.pms.common.constant.Constants;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Aspect
@Component
public class LogAspect {

    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint point, Log logAnnotation) throws Throwable {
        String traceId = UUID.randomUUID().toString().replace("-", "");
        org.slf4j.MDC.put(Constants.TRACE_ID, traceId);
        MethodSignature signature = (MethodSignature) point.getSignature();
        String className = signature.getDeclaringTypeName();
        String methodName = signature.getName();
        String module = logAnnotation.module();
        String operation = logAnnotation.value();
        long start = System.currentTimeMillis();
        log.info("[{}] [{}.{}] 开始执行 - 模块: {}, 操作: {}", traceId, className, methodName, module, operation);
        Object result;
        try {
            result = point.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("[{}] [{}.{}] 执行完成 - 耗时: {}ms", traceId, className, methodName, elapsed);
        } catch (Throwable e) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("[{}] [{}.{}] 执行异常 - 耗时: {}ms, 异常: {}", traceId, className, methodName, elapsed, e.getMessage());
            throw e;
        } finally {
            org.slf4j.MDC.remove(Constants.TRACE_ID);
        }
        return result;
    }
}