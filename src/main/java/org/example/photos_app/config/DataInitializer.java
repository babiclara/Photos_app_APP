package org.example.photos_app.config;
//
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserRole;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

//BUILDER PATTERN - SubscriptionPackage.builder() build()

//DEPENDENCY INJECTION

@Component
@RequiredArgsConstructor
@Profile({"dev", "local"})
public class DataInitializer implements CommandLineRunner {

    private final SubscriptionPackageService packageService;
    private final UserService userService;

    @Transactional
    @Override
    public void run(String... args) {
                packageService.findByName("FREE")
                .orElseGet(() -> packageService.save(
                        SubscriptionPackage.builder()
                                .name("FREE")
                                .maxDailyUploads(5)
                                .maxPhotoSizeMb(5L)
                                .maxTotalStorageMb(500L)
                                .build()
                ));

                packageService.findByName("PRO")
                .orElseGet(() -> packageService.save(
                        SubscriptionPackage.builder()
                                .name("PRO")
                                .maxDailyUploads(20)
                                .maxPhotoSizeMb(20L)
                                .maxTotalStorageMb(5_000L)
                                .build()
                ));

        SubscriptionPackage gold = packageService
                .findByName("GOLD")
                .orElseGet(() -> packageService.save(
                        SubscriptionPackage.builder()
                                .name("GOLD")
                                .maxDailyUploads(100)
                                .maxPhotoSizeMb(50L)
                                .maxTotalStorageMb(20_000L)
                                .build()
                ));

        userService.findByEmail("admin@photos.com").orElseGet(() -> {
            var admin = userService.registerLocalUser(
                    "Admin",
                    "admin@photos.com",
                    "admin123",
                    gold
            );
            admin.setRole(UserRole.ADMIN);
            admin.setAuthProvider(AuthProvider.LOCAL);
            return userService.save(admin);
        });
    }
}
