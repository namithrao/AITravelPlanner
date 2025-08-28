# ADR-004: Observability and Monitoring Strategy

## Status
Accepted

## Context
The Personal Vacation Optimizer is a distributed system with multiple services (Spring Boot, AWS Lambda, Web UI) that requires comprehensive observability to ensure reliability, performance, and user experience. As a personal project, the monitoring solution must be cost-effective while providing actionable insights.

## Decision
We will implement a comprehensive observability strategy using:

1. **Structured Logging** with correlation IDs across all services
2. **Metrics Collection** using Micrometer and Prometheus
3. **Distributed Tracing** with OpenTelemetry
4. **Health Checks** for all service endpoints
5. **Application Events** for business logic monitoring

## Rationale

### Observability Requirements:
- **Distributed Debugging**: Track requests across service boundaries
- **Performance Monitoring**: Identify bottlenecks and optimization opportunities
- **Error Detection**: Quickly identify and diagnose issues
- **Business Insights**: Understand user behavior and system usage
- **Cost Efficiency**: Minimize monitoring costs for personal use

### Technology Choices:

#### Structured Logging:
- **Format**: JSON with consistent field names
- **Correlation IDs**: UUID tracking across all service calls
- **Log Levels**: Appropriate granularity for different environments
- **Centralization**: Aggregated logs for cross-service analysis

#### Metrics:
- **Micrometer**: Spring Boot native metrics library
- **Prometheus**: Industry-standard metrics collection
- **Custom Metrics**: Business-specific measurements
- **Dashboards**: Visualization with Grafana (when needed)

#### Distributed Tracing:
- **OpenTelemetry**: Vendor-neutral instrumentation
- **Trace Context**: Propagated across all service calls
- **Span Attributes**: Rich context for debugging
- **Sampling**: Configurable to control costs

## Implementation

### Correlation ID Filter:
```java
@Component
@Order(1)
public class CorrelationIdFilter implements Filter {
    
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String correlationId = httpRequest.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.trim().isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        
        try {
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);
            chain.doFilter(request, response);
        } finally {
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }
}
```

### Structured Logging Configuration:
```yaml
# application.yml
logging:
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%X{correlationId:-}] [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%X{correlationId:-}] [%thread] %-5level %logger{36} - %msg%n"
  level:
    com.vacationoptimizer: INFO
    org.springframework.web: WARN
    org.springframework.security: WARN
```

### Logging Aspect:
```java
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Around("controllerMethods()")
    public Object logControllerExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        StopWatch stopWatch = new StopWatch();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        log.info("Starting execution: {}.{}", className, methodName);
        
        stopWatch.start();
        try {
            Object result = joinPoint.proceed();
            stopWatch.stop();
            
            log.info("Completed execution: {}.{} in {}ms", 
                className, methodName, stopWatch.getTotalTimeMillis());
            
            return result;
        } catch (Exception e) {
            stopWatch.stop();
            log.error("Failed execution: {}.{} in {}ms - Error: {}", 
                className, methodName, stopWatch.getTotalTimeMillis(), e.getMessage());
            throw e;
        }
    }
}
```

### Metrics Configuration:
```java
@Configuration
public class ObservabilityConfig {

    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> {
            registry.config()
                .commonTags(
                    "application", "vacation-preferences",
                    "service", "vacation-optimizer",
                    "version", "1.0.0"
                );
        };
    }
}
```

### Custom Metrics:
```java
@Aspect
@Component
public class MetricsAspect {

    private final MeterRegistry meterRegistry;

    @Around("serviceMethods()")
    public Object recordServiceMetrics(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        Timer timer = Timer.builder("service.method.duration")
            .tag("class", className)
            .tag("method", methodName)
            .register(meterRegistry);

        return timer.recordCallable(() -> {
            try {
                Object result = joinPoint.proceed();
                meterRegistry.counter("service.method.success",
                    "class", className, "method", methodName).increment();
                return result;
            } catch (Throwable e) {
                meterRegistry.counter("service.method.error",
                    "class", className, "method", methodName,
                    "error", e.getClass().getSimpleName()).increment();
                throw e;
            }
        });
    }
}
```

### Application Events:
```java
// Business Events
@Data
@EqualsAndHashCode(callSuper = false)
public class VacationOptimizationEvent extends ApplicationEvent {
    private final String userId;
    private final EventType eventType;
    private final String destination;
    private final BigDecimal optimizationScore;
    private final long processingTimeMs;
    private final String correlationId;
}

// Event Publisher
@Component
public class EventPublisher {
    
    public void publishVacationOptimizationEvent(String userId, EventType eventType,
                                               String destination, BigDecimal score,
                                               long processingTime) {
        String correlationId = MDC.get("correlationId");
        VacationOptimizationEvent event = new VacationOptimizationEvent(
            this, userId, eventType, destination, score, processingTime, correlationId);
        
        applicationEventPublisher.publishEvent(event);
    }
}

// Event Listener
@EventListener
@Async
public void handleVacationOptimizationEvent(VacationOptimizationEvent event) {
    log.info("STRUCTURED_EVENT vacation_optimization userId={} eventType={} destination='{}' " +
            "optimizationScore={} processingTimeMs={} correlationId={}", 
            event.getUserId(), event.getEventType(), event.getDestination(),
            event.getOptimizationScore(), event.getProcessingTimeMs(), event.getCorrelationId());

    // Record metrics
    meterRegistry.counter("vacation.optimization.event",
        "event_type", event.getEventType().name()).increment();
    
    meterRegistry.timer("vacation.optimization.processing.time")
        .record(Duration.ofMillis(event.getProcessingTimeMs()));
}
```

### Health Checks:
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            long userCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_preferences", Long.class);
            
            return Health.up()
                .withDetail("database", "PostgreSQL")
                .withDetail("user_preferences_count", userCount)
                .build();
        } catch (DataAccessException e) {
            return Health.down()
                .withDetail("database", "PostgreSQL")
                .withDetail("error", e.getMessage())
                .build();
        }
    }
}
```

### Lambda Function Observability:
```javascript
// MCP Server correlation ID
const correlationId = `mcp-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`;

const response = await fetch(`${springBootUrl}/api/preferences/${userId}`, {
  headers: {
    'Authorization': `Bearer ${ctx.authInfo.token}`,
    'Content-Type': 'application/json',
    'X-Correlation-ID': correlationId,
    'User-Agent': 'vacation-optimizer-mcp/1.0.0'
  },
  timeout: 5000
});

console.log(`[${correlationId}] Fetching preferences for user ${userId}`);
```

### OpenTelemetry Configuration:
```yaml
# application.yml
otel:
  traces:
    exporter: otlp
  metrics:
    exporter: otlp
  service:
    name: vacation-preferences
    version: 1.0.0
  resource:
    attributes:
      service.name: vacation-preferences
      service.version: 1.0.0
      service.environment: ${SPRING_PROFILES_ACTIVE:local}
```

## Monitoring Dashboards

### Key Metrics to Track:

#### Performance Metrics:
- **Response Times**: API endpoint latency percentiles (p50, p95, p99)
- **Throughput**: Requests per second for each endpoint
- **Error Rates**: HTTP 4xx/5xx error percentages
- **Database Performance**: Query execution times

#### Business Metrics:
- **User Activity**: Vacation plans validated per day
- **Optimization Success**: Success rate of vacation optimizations
- **Popular Destinations**: Most frequently requested destinations
- **Budget Distributions**: Average vacation budgets

#### System Metrics:
- **Memory Usage**: JVM heap utilization
- **CPU Usage**: Application CPU consumption
- **Database Connections**: Connection pool utilization
- **Cache Hit Rates**: Effectiveness of caching

### Alerting Strategy:

#### Critical Alerts:
- **Service Down**: Health check failures
- **High Error Rate**: >5% error rate sustained for 5 minutes
- **High Latency**: p95 response time >2 seconds
- **Database Issues**: Connection failures or slow queries

#### Warning Alerts:
- **Increased Error Rate**: >2% error rate for 10 minutes
- **Memory Pressure**: >80% heap utilization
- **Cache Misses**: Significant drop in cache hit rate
- **Unusual Traffic**: Sudden spikes in request volume

## Cost Optimization

### Free Tier Strategy:
- **Render Monitoring**: Built-in basic metrics
- **AWS CloudWatch**: Lambda function monitoring included
- **Application Logs**: Structured logging to stdout/files
- **Health Checks**: Simple HTTP endpoint monitoring

### Sampling Configuration:
```yaml
# Reduce tracing costs with sampling
otel:
  traces:
    sampler:
      type: probabilistic
      arg: 0.1  # Sample 10% of traces
```

### Log Retention:
```yaml
# Optimize log storage costs
logging:
  level:
    com.vacationoptimizer: INFO  # Reduce debug logs in production
  logback:
    rollingpolicy:
      max-file-size: 10MB
      max-history: 7  # Keep logs for 7 days
```

## Consequences

### Positive:
- **Rapid Issue Detection**: Proactive identification of problems
- **Performance Insights**: Data-driven optimization opportunities
- **User Experience**: Better understanding of user behavior
- **Debugging Efficiency**: Faster root cause analysis
- **System Understanding**: Clear visibility into system behavior

### Negative:
- **Complexity**: Additional code and configuration overhead
- **Performance Impact**: Minimal but measurable impact on response times
- **Storage Costs**: Logs and metrics require storage
- **Maintenance**: Monitoring infrastructure needs maintenance

### Mitigation Strategies:
- **Asynchronous Processing**: Event publishing doesn't block requests
- **Configurable Levels**: Adjustable logging and metrics granularity
- **Sampling**: Reduce data volume while maintaining insights
- **Automation**: Automated alerting and basic remediation

## Implementation Phases

### Phase 1: Basic Observability
- ✅ Correlation IDs across all services
- ✅ Structured logging with consistent format
- ✅ Basic health checks for all endpoints
- ✅ Application event system

### Phase 2: Enhanced Monitoring
- ✅ Custom metrics for business logic
- ✅ Performance monitoring with detailed timing
- ✅ Error tracking and classification
- ✅ Lambda function observability

### Phase 3: Advanced Analytics (Future)
- User behavior analysis
- Predictive monitoring
- Automated performance optimization
- Cost analysis and optimization

## Related ADRs
- ADR-001: Microservices Architecture
- ADR-002: Firebase Authentication Strategy
- ADR-003: Multi-Criteria Decision Analysis Implementation