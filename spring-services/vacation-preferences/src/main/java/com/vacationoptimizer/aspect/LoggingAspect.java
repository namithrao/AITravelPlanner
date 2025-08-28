package com.vacationoptimizer.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LoggingAspect {

    private final ObjectMapper objectMapper;

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerMethods() {}

    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void serviceMethods() {}

    @Around("controllerMethods()")
    public Object logControllerExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "CONTROLLER");
    }

    @Around("serviceMethods()")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        return logMethodExecution(joinPoint, "SERVICE");
    }

    private Object logMethodExecution(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        log.info("{} - Starting execution: {}.{}", layer, className, methodName);
        
        if (log.isDebugEnabled()) {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                log.debug("{} - Method arguments: {}", layer, Arrays.toString(args));
            }
        }
        
        stopWatch.start();
        
        try {
            Object result = joinPoint.proceed();
            stopWatch.stop();
            
            log.info("{} - Completed execution: {}.{} in {}ms", 
                layer, className, methodName, stopWatch.getTotalTimeMillis());
            
            if (log.isDebugEnabled() && result != null) {
                try {
                    String resultJson = objectMapper.writeValueAsString(result);
                    if (resultJson.length() > 500) {
                        resultJson = resultJson.substring(0, 500) + "...";
                    }
                    log.debug("{} - Method result: {}", layer, resultJson);
                } catch (Exception e) {
                    log.debug("{} - Method result serialization failed: {}", layer, e.getMessage());
                }
            }
            
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            log.error("{} - Failed execution: {}.{} in {}ms - Error: {}", 
                layer, className, methodName, stopWatch.getTotalTimeMillis(), e.getMessage());
            throw e;
        }
    }

    @AfterThrowing(pointcut = "controllerMethods() || serviceMethods()", throwing = "exception")
    public void logException(JoinPoint joinPoint, Exception exception) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        log.error("Exception in {}.{}: {} - {}", 
            className, methodName, exception.getClass().getSimpleName(), exception.getMessage());
        
        if (log.isDebugEnabled()) {
            log.debug("Exception details:", exception);
        }
    }
}