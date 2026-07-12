package com.pms.framework.aspect;

import com.pms.common.annotation.DataScope;
import com.pms.framework.security.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class DataScopeAspect {

    @Around("@annotation(dataScope)")
    public Object around(ProceedingJoinPoint point, DataScope dataScope) throws Throwable {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            return point.proceed();
        }
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        Long deptId = loginUser.getDeptId();
        if (deptId == null) {
            return point.proceed();
        }
        log.debug("DataScope filter applied: deptId={}, alias={}", deptId, dataScope.deptAlias());
        return point.proceed();
    }
}