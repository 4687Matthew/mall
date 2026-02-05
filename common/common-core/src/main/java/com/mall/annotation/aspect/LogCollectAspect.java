package com.mall.annotation.aspect;

import com.alibaba.fastjson2.JSON;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class LogCollectAspect {

    // 定义切点：所有被@Log注解的方法
    @Pointcut("@annotation(com.mall.annotation.LogCollect)")
    public void logPointcut() {}

    @Before("logPointcut()")
    public void beforeLog() {
        log.info("LogCollectAspect切面被触发...");
    }

    // 环绕通知
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        log.info("进入LogCollectAspect切面，方法：{}", joinPoint.getSignature().toLongString());
        // 1. 获取方法信息
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = joinPoint.getSignature().getName();
        String fullMethodName = className + "." + methodName;

        // 2. 获取请求信息
        HttpServletRequest request = getRequest();
        String ip = null;
        if (request != null) {
            ip = getIpAddress(request);
        }

        // 3. 获取方法参数
        Object[] args = joinPoint.getArgs();
        String params = Arrays.stream(args)
                .map(JSON::toJSONString)
                .collect(Collectors.joining(", "));

        // 4. 记录开始时间
        long startTime = System.currentTimeMillis();

        try {
            // 5. 执行原方法
            Object result = joinPoint.proceed();

            // 6. 记录结束时间和执行结果
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;
            String resultStr = JSON.toJSONString(result);

            // 7. 保存日志到数据库
            saveLog(fullMethodName, ip, params, resultStr, executeTime, null);

            return result;
        } catch (Exception e) {
            // 8. 记录异常信息
            long endTime = System.currentTimeMillis();
            long executeTime = endTime - startTime;
            String errorMsg = ExceptionUtils.getStackTrace(e);

            saveLog(fullMethodName, ip, params, null, executeTime, errorMsg);

            throw e;
        }
    }

    private void saveLog(String fullMethodName, String ip, String params, Object o, long executeTime, String errorMsg) {
        log.warn("log------->{}, {}, {}, {}, {}, {}",fullMethodName,ip,params,o,executeTime,errorMsg);

    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest();
        }
        return null;
    }

    private String getIpAddress(HttpServletRequest request) {
        // 获取IP地址的实现
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

}
