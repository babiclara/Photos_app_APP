package org.example.photos_app.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.example.photos_app.repository.PhotoRepository;
import org.example.photos_app.repository.UserRepository;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicLong;

//METRICS - exposes 5 custom application metrics via Actuator/Prometheus

@Component
public class PhotosMetrics {

    private final MeterRegistry registry;
    private final PhotoRepository photoRepository;
    private final UserRepository userRepository;

    private Counter uploadsCounter;
    private Counter downloadsCounter;
    private Counter failedUploadsCounter;
    private Timer uploadTimer;

    private final AtomicLong photosInDb = new AtomicLong(0);
    private final AtomicLong usersInDb = new AtomicLong(0);

    public PhotosMetrics(MeterRegistry registry,
                         PhotoRepository photoRepository,
                         UserRepository userRepository) {
        this.registry = registry;
        this.photoRepository = photoRepository;
        this.userRepository = userRepository;
    }

    @PostConstruct
    public void init() {
        uploadsCounter = Counter.builder("photosapp.uploads.total")
                .description("Total successful photo uploads")
                .register(registry);

        downloadsCounter = Counter.builder("photosapp.downloads.total")
                .description("Total photo downloads")
                .register(registry);

        failedUploadsCounter = Counter.builder("photosapp.failed.uploads.total")
                .description("Total failed uploads")
                .register(registry);

        uploadTimer = Timer.builder("photosapp.upload.duration")
                .description("End to end upload duration")
                .register(registry);

        registry.gauge("photosapp.photos.in.db", photosInDb, holder -> {
            try {
                long c = photoRepository.count();
                holder.set(c);
                return c;
            } catch (Exception e) {
                return holder.get();
            }
        });

        registry.gauge("photosapp.users.in.db", usersInDb, holder -> {
            try {
                long c = userRepository.count();
                holder.set(c);
                return c;
            } catch (Exception e) {
                return holder.get();
            }
        });
    }

    public void recordUpload() {
        uploadsCounter.increment();
    }

    public void recordDownload() {
        downloadsCounter.increment();
    }

    public void recordFailedUpload() {
        failedUploadsCounter.increment();
    }

    public Timer getUploadTimer() {
        return uploadTimer;
    }
}
