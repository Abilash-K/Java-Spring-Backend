package com.example.ecommerce.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    // Pointcut for all controller methods
    @Pointcut("execution(* com.example.ecommerce.controller..*(..))")
    public void controllerMethods() {}

    // Pointcut for all service methods
    @Pointcut("execution(* com.example.ecommerce.service..*(..))")
    public void serviceMethods() {}

    // Pointcut for all repository methods
    @Pointcut("execution(* com.example.ecommerce.repository..*(..))")
    public void repositoryMethods() {}

    // Log around controller methods (request/response + execution time)
    @Around("controllerMethods()")
    public Object logAroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("► [CONTROLLER] {}.{}() called with args: {}", className, methodName, Arrays.toString(args));

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            log.info("◄ [CONTROLLER] {}.{}() returned in {}ms", className, methodName, elapsed);
            return result;
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("✖ [CONTROLLER] {}.{}() threw {} after {}ms: {}",
                    className, methodName, ex.getClass().getSimpleName(), elapsed, ex.getMessage());
            throw ex;
        }
    }

    // Log before service method execution
    @Before("serviceMethods()")
    public void logBeforeService(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("→ [SERVICE] {}.{}() invoked", className, methodName);
    }

    // Log after service method returns successfully
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterService(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("← [SERVICE] {}.{}() completed successfully", className, methodName);
    }

    // Log when service method throws an exception
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Throwable ex) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.error("✖ [SERVICE] {}.{}() threw {}: {}",
                className, methodName, ex.getClass().getSimpleName(), ex.getMessage());
    }

    // Log repository calls
    @Before("repositoryMethods()")
    public void logBeforeRepository(JoinPoint joinPoint) {
        String className = AopProxyUtils.ultimateTargetClass(joinPoint.getTarget()).getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.debug("⇢ [REPOSITORY] {}.{}() called", className, methodName);
    }

    @AfterReturning("repositoryMethods()")
    public void logAfterRepository(JoinPoint joinPoint) {
        String className = AopProxyUtils.ultimateTargetClass(joinPoint.getTarget()).getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.debug("⇠ [REPOSITORY] {}.{}() completed", className, methodName);
    }
}
