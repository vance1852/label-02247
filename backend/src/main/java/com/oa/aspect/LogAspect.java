package com.oa.aspect;

import com.oa.entity.SysLog;
import com.oa.mapper.SysLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final SysLogMapper sysLogMapper;

    @Pointcut("execution(* com.oa.controller..*.*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        Object result = point.proceed();
        
        long duration = System.currentTimeMillis() - startTime;
        
        try {
            saveLog(point, duration);
        } catch (Exception e) {
            log.error("保存日志失败", e);
        }
        
        return result;
    }

    private void saveLog(ProceedingJoinPoint point, long duration) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) return;

        HttpServletRequest request = attributes.getRequest();
        
        SysLog sysLog = new SysLog();
        sysLog.setUserId((Long) request.getAttribute("userId"));
        sysLog.setUsername((String) request.getAttribute("username"));
        sysLog.setOperation(request.getMethod() + " " + request.getRequestURI());
        sysLog.setMethod(point.getSignature().getDeclaringTypeName() + "." + point.getSignature().getName());
        sysLog.setParams(Arrays.toString(point.getArgs()));
        sysLog.setIp(getIpAddress(request));
        sysLog.setDuration(duration);
        
        sysLogMapper.insert(sysLog);
        
        log.debug("请求: {} 耗时: {}ms", sysLog.getOperation(), duration);
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
