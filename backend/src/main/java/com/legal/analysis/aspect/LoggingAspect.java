package com.legal.analysis.aspect;

import com.legal.analysis.entity.SystemLog;
import com.legal.analysis.service.SystemLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 操作日志AOP切面
 * 自动记录controller层的操作，用于审计跟踪
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 拦截controller层的所有非get请求（POST、PUT、DELETE、PATCH）
     */
    @Pointcut("execution(public * com.legal.analysis.controller.*.*(..)) && " +
            "!@org.springframework.web.bind.annotation.GetMapping && " +
            "!execution(public * com.legal.analysis.controller.AuthController.login(..))")
    public void operationLog() {
    }

    @Around("operationLog()")
    public Object recordLog(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String result = "SUCCESS";
        String errorMessage = null;
        Object returnValue = null;

        try {
            // 获取请求信息
            HttpServletRequest request = getHttpServletRequest();
            String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
            String requestPath = request != null ? request.getRequestURI() : "UNKNOWN";

            // 获取认证信息
            Long userId = getUserIdFromSecurityContext();
            String username = getUsernameFromSecurityContext();

            // 执行方法
            returnValue = joinPoint.proceed();

            return returnValue;
        } catch (Throwable e) {
            result = "FAIL";
            errorMessage = e.getMessage();
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long durationMs = endTime - startTime;

            // 异步保存日志
            saveLog(joinPoint, durationMs, result, errorMessage);
        }
    }

    /**
     * 保存日志到数据库
     */
    private void saveLog(ProceedingJoinPoint joinPoint, long durationMs, String result, String errorMessage) {
        try {
            HttpServletRequest request = getHttpServletRequest();
            if (request == null) {
                return;
            }

            Long userId = getUserIdFromSecurityContext();
            String username = getUsernameFromSecurityContext();
            String ipAddress = getClientIpAddress(request);
            String userAgent = request.getHeader("User-Agent");
            String httpMethod = request.getMethod();
            String requestPath = request.getRequestURI();

            // 从方法名和参数推断操作类型和对象
            String methodName = joinPoint.getSignature().getName();
            String actionType = inferActionType(methodName, httpMethod);
            String objectType = inferObjectType(requestPath);
            Long objectId = inferObjectId(joinPoint.getArgs());

            SystemLog systemLog = SystemLog.builder()
                    .userId(userId)
                    .username(username)
                    .actionType(actionType)
                    .objectType(objectType)
                    .objectId(objectId)
                    .detail(methodName)
                    .httpMethod(httpMethod)
                    .requestPath(requestPath)
                    .result(result)
                    .errorMessage(errorMessage)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .durationMs(durationMs)
                    .createTime(LocalDateTime.now())
                    .build();

            systemLogService.logOperation(systemLog);
        } catch (Exception e) {
            logger.error("保存操作日志失败", e);
        }
    }

    /**
     * 获取HTTP请求对象
     */
    private HttpServletRequest getHttpServletRequest() {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (requestAttributes instanceof ServletRequestAttributes) {
                return ((ServletRequestAttributes) requestAttributes).getRequest();
            }
        } catch (IllegalStateException e) {
            logger.debug("无法获取HTTP请求");
        }
        return null;
    }

    /**
     * 从安全上下文获取用户ID
     */
    private Long getUserIdFromSecurityContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof String) {
                    try {
                        return Long.parseLong((String) principal);
                    } catch (NumberFormatException e) {
                        return null;
                    }
                }
            }
        } catch (Exception e) {
            logger.debug("无法获取用户ID");
        }
        return null;
    }

    /**
     * 从安全上下文获取用户名
     */
    private String getUsernameFromSecurityContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                return authentication.getName();
            }
        } catch (Exception e) {
            logger.debug("无法获取用户名");
        }
        return "UNKNOWN";
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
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
        // 如果是多个IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 推断操作类型
     */
    private String inferActionType(String methodName, String httpMethod) {
        return switch (httpMethod) {
            case "POST" -> methodName.contains("create") || methodName.contains("upload") ? "CREATE" : "EXECUTE";
            case "PUT" -> "UPDATE";
            case "DELETE" -> "DELETE";
            case "PATCH" -> "UPDATE";
            default -> "OTHER";
        };
    }

    /**
     * 推断操作对象类型
     */
    private String inferObjectType(String requestPath) {
        if (requestPath.contains("/document")) {
            return "document";
        } else if (requestPath.contains("/analysis")) {
            return "analysis_task";
        } else if (requestPath.contains("/knowledge")) {
            return "knowledge";
        } else if (requestPath.contains("/user")) {
            return "user";
        }
        return "unknown";
    }

    /**
     * 推断操作对象ID（从请求参数中提取，如 /api/document/123 中的 123）
     */
    private Long inferObjectId(Object[] args) {
        // 此处可以通过反射或其他方式从方法参数中提取ID
        // 简化起见，这里返回 null，实际应用可根据需要完善
        return null;
    }
}
