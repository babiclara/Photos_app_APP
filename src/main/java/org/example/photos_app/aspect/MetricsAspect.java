package org.example.photos_app.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.photos_app.metrics.PhotosMetrics;
import org.springframework.stereotype.Component;

//ASPECT - increments upload/download counters around service/controller calls

@Aspect
@Component
public class MetricsAspect {

    private final PhotosMetrics metrics;

    public MetricsAspect(PhotosMetrics metrics) {
        this.metrics = metrics;
    }

    @Around("execution(* org.example.photos_app.service.PhotoService.uploadPhoto(..))")
    public Object trackUpload(ProceedingJoinPoint pjp) throws Throwable {
        try {
            Object result = pjp.proceed();
            metrics.recordUpload();
            return result;
        } catch (Throwable t) {
            metrics.recordFailedUpload();
            throw t;
        }
    }

    @Around("execution(* org.example.photos_app.controller.PhotoController.downloadPhoto(..))")
    public Object trackDownload(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed();
        metrics.recordDownload();
        return result;
    }
}
