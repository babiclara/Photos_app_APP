package org.example.photos_app.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

//ASPECT - logs service/controller calls and exceptions in one place

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* org.example.photos_app.service.impl..*(..))")
    public void logServiceCall(JoinPoint joinPoint) {
        log.info("[SERVICE-CALL] {} args={}",
                joinPoint.getSignature().toShortString(),
                Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "execution(* org.example.photos_app.service.impl..*(..))",
            returning = "result")
    public void logServiceReturn(JoinPoint joinPoint, Object result) {
        log.info("[SERVICE-RETURN] {} returned={}",
                joinPoint.getSignature().toShortString(),
                result);
    }

    @AfterThrowing(pointcut = "execution(* org.example.photos_app.service..*(..)) " +
            "|| execution(* org.example.photos_app.controller..*(..))",
            throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        log.error("[EXCEPTION] in {}: {}",
                joinPoint.getSignature().toShortString(),
                ex.getMessage());
    }

    @Before("execution(* org.example.photos_app.controller..*(..))")
    public void logControllerCall(JoinPoint joinPoint) {
        log.info("[CONTROLLER-HIT] {}", joinPoint.getSignature().toShortString());
    }
}
