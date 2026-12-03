package com.employee.management.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger =
            LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.employee.management.controller.*.*(..))")
    public void logBeforeControllerMethod(JoinPoint joinPoint) {

        String methodName =
                joinPoint.getSignature().getName();

        logger.info("Executing controller method: {}", methodName);
    }
    @Around("execution(* com.employee.management.controller.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint)
            throws Throwable {

        long startTime = System.currentTimeMillis();

        String methodName = joinPoint.getSignature().getName();

        try {
            return joinPoint.proceed();
        } finally {
            long executionTime =
                    System.currentTimeMillis() - startTime;

            logger.info(
                    "Method: {} | Execution Time: {} ms",
                    methodName,
                    executionTime
            );
        }
    }
}