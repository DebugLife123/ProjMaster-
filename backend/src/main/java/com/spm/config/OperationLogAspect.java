package com.spm.config;

import com.spm.entity.OperationLog;
import com.spm.mapper.OperationLogMapper;
import com.spm.security.JwtUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;

    @Pointcut("execution(* com.spm.controller.*.*(..))")
    public void controllerPointcut() {
    }

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        String methodName = point.getSignature().getName();
        String className = point.getTarget().getClass().getSimpleName();

        try {
            Object result = point.proceed();
            long duration = System.currentTimeMillis() - beginTime;
            if (!methodName.contains("list") && !methodName.equals("me")) {
                saveLog(className, methodName, point, null, duration, 0);
            }
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - beginTime;
            saveLog(className, methodName, point, e.getMessage(), duration, 1);
            throw e;
        }
    }

    private void saveLog(String className, String methodName, ProceedingJoinPoint point,
                         String errorMsg, long duration, int status) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder
                    .getRequestAttributes()).getRequest();

            OperationLog logEntity = new OperationLog();
            logEntity.setModule(className.replace("Controller", ""));
            logEntity.setOperation(methodName);
            logEntity.setMethod(className + "." + methodName);
            logEntity.setIp(getIpAddress(request));
            logEntity.setDuration(duration);
            logEntity.setStatus(status);

            if (errorMsg != null) {
                logEntity.setResponseResult(errorMsg);
            }

            try {
                JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext()
                        .getAuthentication().getPrincipal();
                if (user != null) {
                    logEntity.setUserId(user.getId());
                    logEntity.setUsername(user.getUsername());
                }
            } catch (Exception e) {
                logEntity.setUserId(0L);
                logEntity.setUsername("anonymous");
            }

            operationLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.error("保存操作日志失败", e);
        }
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
