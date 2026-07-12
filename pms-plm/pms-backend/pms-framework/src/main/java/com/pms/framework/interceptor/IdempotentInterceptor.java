package com.pms.framework.interceptor;

import com.pms.common.constant.Constants;
import com.pms.common.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class IdempotentInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String requestId = request.getHeader("X-Request-Id");
        if (requestId == null || requestId.isEmpty()) {
            return true;
        }
        String key = Constants.IDEMPOTENT_KEY_PREFIX + requestId;
        if (redisUtils.hasKey(key)) {
            log.warn("Duplicate request detected: {}", requestId);
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":409,\"message\":\"请勿重复提交\"}");
                response.setStatus(200);
            } catch (Exception ignored) {
            }
            return false;
        }
        redisUtils.set(key, "1", 5, TimeUnit.MINUTES);
        return true;
    }
}