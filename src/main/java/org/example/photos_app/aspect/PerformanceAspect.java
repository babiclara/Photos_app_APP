package org.example.photos_app.aspect;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

//ASPECT - measures method execution time and feeds it to Micrometer

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    private final MeterRegistry meterRegistry;

    public PerformanceAspect(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Around("execution(* org.example.photos_app.service.impl..*(..))")
    public Object measureService(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "photosapp.service.timer");
    }

    @Around("execution(* org.example.photos_app.service.PhotoService.uploadPhoto(..))")
    public Object measureUpload(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "photosapp.upload.timer");
    }

    @Around("execution(* org.example.photos_app.service.ImageProcessingService.*(..))")
    public Object measureImageProcessing(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "photosapp.image.processing.timer");
    }

    @Around("execution(* org.example.photos_app.controller.PhotoController.*(..))")
    public Object measureController(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "photosapp.controller.timer");
    }

    @Around("execution(* org.example.photos_app.repository..*(..))")
    public Object measureRepository(ProceedingJoinPoint pjp) throws Throwable {
        return measure(pjp, "photosapp.repository.timer");
    }

    private Object measure(ProceedingJoinPoint pjp, String metricName) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            long durationNanos = System.nanoTime() - start;
            Timer timer = Timer.builder(metricName)
                    .tag("method", pjp.getSignature().toShortString())
                    .register(meterRegistry);
            timer.record(durationNanos, TimeUnit.NANOSECONDS);

            log.debug("[PERF] {} took {} ms",
                    pjp.getSignature().toShortString(),
                    TimeUnit.NANOSECONDS.toMillis(durationNanos));
        }
    }
}
