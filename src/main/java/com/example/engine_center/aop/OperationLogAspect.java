package com.example.engine_center.aop;

import com.example.engine_center.common.OperationLog;
import com.example.engine_center.service.monitor.ExecutionLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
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

    private final ExecutionLogService executionLogService;
    private final ObjectMapper objectMapper;

    @Pointcut("@annotation(com.example.engine_center.common.OperationLog)")
    public void operationLogPointCut() {
    }

    @AfterReturning("operationLogPointCut()")
    public void saveOperationLog(JoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            OperationLog operationLog = method.getAnnotation(OperationLog.class);

            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return;
            }
            HttpServletRequest request = attributes.getRequest();

            String userId = request.getHeader("X-User-Id");
            String username = request.getHeader("X-Username");

            if (userId == null) {
                userId = "system";
                username = "系统用户";
            }

            Object[] args = joinPoint.getArgs();
            String params = objectMapper.writeValueAsString(args);

            executionLogService.logOperation(
                    userId,
                    username,
                    operationLog.module(),
                    operationLog.type(),
                    operationLog.description(),
                    null,
                    method.getName(),
                    null,
                    params
            );

        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }
}
