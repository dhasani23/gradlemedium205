package com.gradlemedium205.common.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

/**
 * Aspect for logging method execution details across all application modules.
 * This includes:
 * - Method entry with parameters
 * - Method exit with return values
 * - Method execution time
 * - Exception handling
 */
@Aspect
@Component
public class LoggingAspect {

    // Logger instance for the aspect
    private final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    
    /**
     * Around advice that measures and logs method execution time.
     * Wraps the method execution in a StopWatch to measure performance.
     * 
     * @param joinPoint The proceeding join point
     * @return The result of the method execution
     * @throws Throwable If an error occurs during method execution
     */
    @Around("execution(* com.gradlemedium205..*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodSignature = getMethodSignature(joinPoint);
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        try {
            // Execute the actual method
            Object result = joinPoint.proceed();
            stopWatch.stop();
            
            // Log execution time
            logger.debug("Execution time of {} is {} ms", 
                    methodSignature, 
                    stopWatch.getTotalTimeMillis());
            
            return result;
        } catch (Throwable throwable) {
            stopWatch.stop();
            logger.error("Exception in {} after {} ms", 
                    methodSignature, 
                    stopWatch.getTotalTimeMillis());
            throw throwable;
        }
    }
    
    /**
     * Before advice that logs method entry with parameter values.
     * Provides visibility into what parameters were passed to methods.
     * 
     * @param joinPoint The join point
     */
    @Before("execution(* com.gradlemedium205..*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodSignature = getMethodSignature(joinPoint);
        Object[] args = joinPoint.getArgs();
        
        if (args.length == 0) {
            logger.debug("Entering method: {} with no arguments", methodSignature);
        } else {
            // Filter out sensitive data in production environments
            // TODO: Add parameter sanitization for sensitive data
            logger.debug("Entering method: {} with arguments: {}", 
                    methodSignature, 
                    Arrays.toString(args));
        }
    }
    
    /**
     * AfterReturning advice that logs method exit with return value.
     * Provides visibility into the results returned from methods.
     * 
     * @param joinPoint The join point
     * @param result The method result
     */
    @AfterReturning(
            pointcut = "execution(* com.gradlemedium205..*.*(..))",
            returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String methodSignature = getMethodSignature(joinPoint);
        
        if (result == null) {
            logger.debug("Method {} completed and returned null", methodSignature);
        } else {
            // FIXME: Add handling for large result objects to prevent log bloat
            logger.debug("Method {} completed and returned: {}", 
                    methodSignature,
                    result.toString());
        }
    }
    
    /**
     * AfterThrowing advice that logs exceptions thrown from methods.
     * Provides detailed exception logging for better troubleshooting.
     * 
     * @param joinPoint The join point
     * @param exception The thrown exception
     */
    @AfterThrowing(
            pointcut = "execution(* com.gradlemedium205..*.*(..))",
            throwing = "exception")
    public void logException(JoinPoint joinPoint, Exception exception) {
        String methodSignature = getMethodSignature(joinPoint);
        
        logger.error("Exception in method {}: {} - {}", 
                methodSignature,
                exception.getClass().getName(),
                exception.getMessage());
        
        // For certain critical exceptions, log the stack trace
        // This helps with debugging but should be used selectively
        if (isCriticalException(exception)) {
            logger.error("Stack trace for critical exception:", exception);
        }
    }
    
    /**
     * Utility method to determine if an exception requires detailed logging.
     * 
     * @param exception The exception to check
     * @return True if the exception is considered critical
     */
    private boolean isCriticalException(Exception exception) {
        // Consider certain exceptions as critical and requiring full stack traces
        return exception instanceof NullPointerException ||
               exception instanceof IllegalArgumentException ||
               exception instanceof SecurityException;
    }
    
    /**
     * Utility method to get method signature string in a readable format.
     * Creates a consistent format for method signatures in logs.
     * 
     * @param joinPoint The join point
     * @return Formatted method signature string
     */
    private String getMethodSignature(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        
        return className + "." + methodName + "()";
    }
}