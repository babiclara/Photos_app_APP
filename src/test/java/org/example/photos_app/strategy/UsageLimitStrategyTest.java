package org.example.photos_app.strategy;

import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.service.strategy.FreeUsageLimitStrategy;
import org.example.photos_app.service.strategy.UsageLimitStrategy;
import org.example.photos_app.service.strategy.UsageLimitStrategyFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

//UNIT TEST - covers the Strategy + Factory layer (architecturally separate from service layer)

class UsageLimitStrategyTest {

    @Test
    @DisplayName("Factory - returns FreeUsageLimitStrategy for FREE package")
    void factory_returnsFreeStrategy() {
        SubscriptionPackage pack = SubscriptionPackage.builder()
                .name("FREE")
                .maxDailyUploads(5)
                .maxPhotoSizeMb(2L)
                .maxTotalStorageMb(50L)
                .build();

        UsageLimitStrategy strategy = UsageLimitStrategyFactory.forPackage(pack);

        assertThat(strategy).isInstanceOf(FreeUsageLimitStrategy.class);
    }

    @Test
    @DisplayName("Factory - throws on null package")
    void factory_throwsOnNullPackage() {
        assertThatThrownBy(() -> UsageLimitStrategyFactory.forPackage(null))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("FreeUsageLimitStrategy - rejects photo larger than allowed")
    void freeStrategy_rejectsOversizedPhoto() {
        SubscriptionPackage pack = SubscriptionPackage.builder()
                .name("FREE")
                .maxDailyUploads(5)
                .maxPhotoSizeMb(1L)
                .maxTotalStorageMb(50L)
                .build();

        User user = new User();
        user.setSubscriptionPackage(pack);
        user.setUploadsToday(0);
        user.setCurrentStorageUsedMb(0);

        FreeUsageLimitStrategy strategy = new FreeUsageLimitStrategy();
        double twoMbInBytes = 2 * 1024 * 1024;

        assertThatThrownBy(() -> strategy.validateAndUpdateUsage(user, twoMbInBytes))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("larger than allowed");
    }

    @Test
    @DisplayName("FreeUsageLimitStrategy - rejects when daily limit reached")
    void freeStrategy_rejectsOverDailyLimit() {
        SubscriptionPackage pack = SubscriptionPackage.builder()
                .name("FREE")
                .maxDailyUploads(2)
                .maxPhotoSizeMb(10L)
                .maxTotalStorageMb(100L)
                .build();

        User user = new User();
        user.setSubscriptionPackage(pack);
        user.setUploadsToday(2);
        user.setCurrentStorageUsedMb(0);
        user.setLastUploadAt(java.time.LocalDateTime.now());

        FreeUsageLimitStrategy strategy = new FreeUsageLimitStrategy();

        assertThatThrownBy(() ->
                strategy.validateAndUpdateUsage(user, 1024.0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("daily upload limit");
    }

    @Test
    @DisplayName("FreeUsageLimitStrategy - updates usage on successful upload")
    void freeStrategy_updatesUsageCorrectly() {
        SubscriptionPackage pack = SubscriptionPackage.builder()
                .name("FREE")
                .maxDailyUploads(5)
                .maxPhotoSizeMb(10L)
                .maxTotalStorageMb(100L)
                .build();

        User user = new User();
        user.setSubscriptionPackage(pack);
        user.setUploadsToday(1);
        user.setCurrentStorageUsedMb(5.0);

        FreeUsageLimitStrategy strategy = new FreeUsageLimitStrategy();
        double oneMbInBytes = 1024 * 1024;

        strategy.validateAndUpdateUsage(user, oneMbInBytes);

        assertThat(user.getUploadsToday()).isEqualTo(2);
        assertThat(user.getCurrentStorageUsedMb()).isEqualTo(6.0);
        assertThat(user.getLastUploadAt()).isNotNull();
    }
}
