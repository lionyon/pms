package com.pms.common.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimiter {

    String key() default "";

    int time() default 60;

    int count() default 10;

    LimitType limitType() default LimitType.IP;

    enum LimitType {
        IP,
        USER
    }
}