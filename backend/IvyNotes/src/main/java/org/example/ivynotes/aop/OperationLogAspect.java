package org.example.ivynotes.aop;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.ivynotes.mapper.OperationLogMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.utils.IpUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 操作日志切面（AOP）
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    private final OperationLogMapper logMapper;
    private final ObjectMapper objectMapper;
    private final IpUtils ipUtils;

    public OperationLogAspect(OperationLogMapper logMapper, ObjectMapper objectMapper,
                              IpUtils ipUtils) {
        this.logMapper = logMapper;
        this.objectMapper = objectMapper;
        this.ipUtils = ipUtils;
    }

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint point, OperationLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result;
        int status = 1;
        try {
            result = point.proceed();
        } catch (Throwable e) {
            status = 0;
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            try {
                String rawIp = getClientIp();
                org.example.ivynotes.entity.OperationLog entity =
                        new org.example.ivynotes.entity.OperationLog();
                entity.setUserId(SecurityUtils.getCurrentUserId());
                entity.setUsername(SecurityUtils.getCurrentRealName());
                entity.setOperation(opLog.value());
                entity.setMethod(point.getSignature().toLongString());
                entity.setParams(objectMapper.writeValueAsString(safeArgs(point.getArgs())));
                entity.setIp(rawIp + " (" + ipUtils.parseIp(rawIp) + ")");
                entity.setDuration(duration);
                entity.setStatus(status);
                logMapper.insert(entity);
            } catch (Exception e) {
                log.error("操作日志记录失败", e);
            }
        }
        return result;
    }

    /**
     * 将方法参数转为可安全序列化的对象，MultipartFile 替换为摘要信息
     */
    private Object[] safeArgs(Object[] args) {
        if (args == null) return new Object[0];
        Object[] safe = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof MultipartFile file) {
                Map<String, Object> info = new LinkedHashMap<>();
                info.put("_type", "MultipartFile");
                info.put("filename", file.getOriginalFilename());
                info.put("size", file.getSize());
                safe[i] = info;
            } else {
                safe[i] = args[i];
            }
        }
        return safe;
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                return ip;
            }
        } catch (Exception ignored) {}
        return "";
    }
}