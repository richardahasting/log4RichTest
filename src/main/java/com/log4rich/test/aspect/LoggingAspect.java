package com.log4rich.test.aspect;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * AOP Aspect to demonstrate logging from aspect-oriented programming.
 * This tests that log4Rich works correctly in AOP woven code.
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LogManager.getLogger(LoggingAspect.class);

    /**
     * Pointcut for all controller methods.
     */
    @Pointcut("within(com.log4rich.test.controller..*)")
    public void controllerMethods() {}

    /**
     * Pointcut for all service methods.
     */
    @Pointcut("within(com.log4rich.test.service..*)")
    public void serviceMethods() {}

    /**
     * Pointcut for all repository methods.
     */
    @Pointcut("within(com.log4rich.test.repository..*)")
    public void repositoryMethods() {}

    /**
     * Log before controller method execution.
     */
    @Before("controllerMethods()")
    public void logBeforeController(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().toShortString();
        Object[] args = joinPoint.getArgs();

        ThreadContext.put("aspectPhase", "before");
        ThreadContext.put("targetMethod", methodName);

        logger.debug("AOP Before: {} with args: {}",
                methodName,
                args.length > 0 ? Arrays.toString(args) : "none");
    }

    /**
     * Log after controller method execution.
     */
    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void logAfterController(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().toShortString();

        ThreadContext.put("aspectPhase", "afterReturning");

        logger.debug("AOP AfterReturning: {} returned: {}",
                methodName,
                result != null ? result.getClass().getSimpleName() : "null");
    }

    /**
     * Log when controller method throws exception.
     */
    @AfterThrowing(pointcut = "controllerMethods()", throwing = "exception")
    public void logControllerException(JoinPoint joinPoint, Throwable exception) {
        String methodName = joinPoint.getSignature().toShortString();

        ThreadContext.put("aspectPhase", "afterThrowing");

        logger.error("AOP AfterThrowing: {} threw: {} - {}",
                methodName,
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }

    /**
     * Around advice for service methods - measures execution time.
     */
    @Around("serviceMethods()")
    public Object measureServiceMethodTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();

        ThreadContext.put("aspectPhase", "around");
        ThreadContext.put("targetMethod", methodName);

        long startTime = System.nanoTime();

        try {
            logger.trace("AOP Around: Starting {}", methodName);
            Object result = joinPoint.proceed();
            long duration = (System.nanoTime() - startTime) / 1_000_000;

            logger.debug("AOP Around: {} completed in {} ms", methodName, duration);

            if (duration > 100) {
                logger.warn("AOP Around: Slow method detected - {} took {} ms", methodName, duration);
            }

            return result;
        } catch (Throwable t) {
            long duration = (System.nanoTime() - startTime) / 1_000_000;
            logger.error("AOP Around: {} failed after {} ms", methodName, duration, t);
            throw t;
        } finally {
            ThreadContext.remove("aspectPhase");
            ThreadContext.remove("targetMethod");
        }
    }
}
