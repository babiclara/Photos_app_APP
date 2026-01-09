package org.example.photos_app.scheduler;
//
import lombok.RequiredArgsConstructor;
import org.example.photos_app.service.UserService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

//scheduler

@Component
@RequiredArgsConstructor
public class ScheduledPackageChangeJob {

    private final UserService userService;

    @Scheduled(cron = "0 0 0 * * *")
    public void applyScheduledPackageChanges() {
        userService.applyScheduledPackageChanges();
    }
}
