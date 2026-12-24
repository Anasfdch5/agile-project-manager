package com.ensa.agile.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.ensa.agile.service..*.*(..))")
    public void serviceLayer() {
    }

    @Around("serviceLayer()")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String method = joinPoint.getSignature().getDeclaringTypeName()
                + "." + joinPoint.getSignature().getName();
        try {
            Object result = joinPoint.proceed();
            logger.info("{} termine en {} ms", method,
                    System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            logger.error("{} a echoue apres {} ms : {}", method,
                    System.currentTimeMillis() - start, ex.getMessage());
            throw ex;
        }
    }
}