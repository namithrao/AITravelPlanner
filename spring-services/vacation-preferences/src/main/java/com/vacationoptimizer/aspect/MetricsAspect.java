package com.vacationoptimizer.aspect;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class MetricsAspect {

    private final MeterRegistry meterRegistry;
    private final ConcurrentHashMap<String, Timer> timers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Counter> counters = new ConcurrentHashMap<>();

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerMethods() {}

    @Pointcut("within(@org.springframework.stereotype.Service *)")
    public void serviceMethods() {}

    @Around("controllerMethods()")
    public Object recordControllerMetrics(ProceedingJoinPoint joinPoint) throws Throwable {
        return recordMethodMetrics(joinPoint, "controller");
    }

    @Around("serviceMethods()")
    public Object recordServiceMetrics(ProceedingJoinPoint joinPoint) throws Throwable {
        return recordMethodMetrics(joinPoint, "service");
    }

    private Object recordMethodMetrics(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String metricName = String.format("%s.%s.%s", layer, className, methodName);
        
        Timer timer = timers.computeIfAbsent(metricName, name -> 
            Timer.builder(name + ".duration")
                .description("Execution time for " + name)
                .tag("layer", layer)
                .tag("class", className)
                .tag("method", methodName)
                .register(meterRegistry));
        
        Counter successCounter = counters.computeIfAbsent(metricName + ".success", name ->
            Counter.builder(name)
                .description("Successful executions for " + metricName)
                .tag("layer", layer)
                .tag("class", className)
                .tag("method", methodName)
                .register(meterRegistry));
        
        Counter errorCounter = counters.computeIfAbsent(metricName + ".error", name ->
            Counter.builder(name)
                .description("Failed executions for " + metricName)
                .tag("layer", layer)
                .tag("class", className)
                .tag("method", methodName)
                .register(meterRegistry));

        return timer.recordCallable(() -> {
            try {
                Object result = joinPoint.proceed();
                successCounter.increment();
                return result;
            } catch (Throwable e) {
                errorCounter.increment();
                
                // Record specific error metrics
                Counter specificErrorCounter = counters.computeIfAbsent(
                    metricName + ".error." + e.getClass().getSimpleName(), name ->
                        Counter.builder(name)
                            .description("Specific error type for " + metricName)
                            .tag("layer", layer)
                            .tag("class", className)
                            .tag("method", methodName)
                            .tag("error_type", e.getClass().getSimpleName())
                            .register(meterRegistry));
                specificErrorCounter.increment();
                
                throw (RuntimeException) e;
            }
        });
    }
}