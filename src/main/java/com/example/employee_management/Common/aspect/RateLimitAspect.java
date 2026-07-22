package com.example.employee_management.Common.aspect;

import com.example.employee_management.Common.anotation.RateLimit;
import com.example.employee_management.Enum.ErrorCode;
import com.example.employee_management.Exception.AppException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {
    private final StringRedisTemplate stringRedisTemplate;

    @Before("@annotation(rateLimit)")
    public void beforeRequest(JoinPoint joinPoint, RateLimit rateLimit) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return;
        HttpServletRequest request = attributes.getRequest();
        // get ip of client
        String ip = request.getRemoteAddr();
        String apiPath = request.getRequestURI();
        String redisKey = "rateLimit:" + ip + ":" + apiPath;

        Long currentRequests = stringRedisTemplate.opsForValue().increment(redisKey);
        if (currentRequests != null) {
            if (currentRequests == 1) {
                stringRedisTemplate.expire(redisKey, rateLimit.period(), TimeUnit.SECONDS);
            }

            if (currentRequests > rateLimit.limit()) {
                throw new AppException(ErrorCode.TOO_MANY_REQUESTS);
            }
        }

    }
}
