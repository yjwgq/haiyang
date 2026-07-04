package com.ocean.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ocean.annotation.SysLogAnnotation;
import com.ocean.model.SysLog;
import com.ocean.service.SysLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 系统日志AOP切面
 * 拦截带有@SysLogAnnotation注解的方法，自动记录操作日志
 */
@Aspect
@Component
public class SysLogAspect {

    private final SysLogService sysLogService;
    private final ObjectMapper objectMapper;

    public SysLogAspect(SysLogService sysLogService) {
        this.sysLogService = sysLogService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 定义切点：拦截所有带有@SysLogAnnotation注解的方法
     */
    @Pointcut("@annotation(com.ocean.annotation.SysLogAnnotation)")
    public void logPointCut() {
    }

    /**
     * 环绕通知：在方法执行前后记录日志
     */
    @Around("logPointCut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        
        // 执行目标方法
        Object result = point.proceed();
        
        // 执行时长(毫秒)
        long time = System.currentTimeMillis() - beginTime;

        // 异步保存日志
        saveSysLog(point, time);

        return result;
    }

    /**
     * 保存系统日志
     */
    private void saveSysLog(ProceedingJoinPoint joinPoint, long time) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            SysLog sysLog = new SysLog();

            // 获取注解的操作描述
            SysLogAnnotation sysLogAnnotation = method.getAnnotation(SysLogAnnotation.class);
            if (sysLogAnnotation != null) {
                sysLog.setOperation(sysLogAnnotation.value());
            }

            // 获取请求的类名和方法名
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = signature.getName();
            sysLog.setMethod(className + "." + methodName + "()");

            // 获取请求参数
            Object[] args = joinPoint.getArgs();
            try {
                String params = objectMapper.writeValueAsString(args);
                // 参数过长时截断
                if (params.length() > 2000) {
                    params = params.substring(0, 2000) + "...";
                }
                sysLog.setParams(params);
            } catch (Exception e) {
                sysLog.setParams("参数序列化失败");
            }

            // 获取request
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                
                // 获取用户名
                String username = (String) request.getAttribute("username");
                if (username == null || username.isEmpty()) {
                    username = "未知用户";
                }
                sysLog.setUsername(username);

                // 获取IP地址
                sysLog.setIp(getIpAddress(request));
            }

            // 设置执行时长
            sysLog.setTime(time);

            // 保存日志
            sysLogService.save(sysLog);
        } catch (Exception e) {
            // 日志保存失败不影响业务，只打印异常信息
            System.err.println("保存系统日志失败: " + e.getMessage());
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于多级代理，取第一个非unknown的IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0];
        }
        return ip;
    }
}

