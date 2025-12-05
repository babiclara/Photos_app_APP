package org.example.photos_app.service.strategy;

import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ProUsageLimitStrategy implements UsageLimitStrategy {

    private static final int DAILY_MULTIPLIER = 2;
    private static final int STORAGE_MULTIPLIER = 2;

    @Override
    public void validateAndUpdateUsage(User user, long photoSizeBytes) {
        SubscriptionPackage pack = user.getSubscriptionPackage();
        if (pack == null) {
            throw new IllegalStateException("User has no subscription package.");
        }

        if (user.getLastUploadAt() != null &&
                !user.getLastUploadAt().toLocalDate().isEqual(LocalDate.now())) {
            user.setUploadsToday(0);
        }

        long photoSizeMb = bytesToMb(photoSizeBytes);

        int uploadsToday = user.getUploadsToday() != null ? user.getUploadsToday() : 0;
        long currentStorageMb = user.getCurrentStorageUsedMb() != null ? user.getCurrentStorageUsedMb() : 0L;

        int newUploadsToday = uploadsToday + 1;
        long newStorageMb = currentStorageMb + photoSizeMb;

        if (pack.getMaxPhotoSizeMb() != null && photoSizeMb > pack.getMaxPhotoSizeMb()) {
            throw new IllegalStateException("Photo is larger than allowed for your PRO package.");
        }

        Integer baseDaily = pack.getMaxDailyUploads();
        if (baseDaily != null) {
            int effectiveDailyLimit = baseDaily * DAILY_MULTIPLIER;
            if (newUploadsToday > effectiveDailyLimit) {
                throw new IllegalStateException("You exceeded the daily upload limit for PRO package.");
            }
        }

        Long baseStorage = pack.getMaxTotalStorageMb();
        if (baseStorage != null) {
            long effectiveStorageLimit = baseStorage * STORAGE_MULTIPLIER;
            if (newStorageMb > effectiveStorageLimit) {
                throw new IllegalStateException("You exceeded the total storage limit for PRO package.");
            }
        }

        user.setUploadsToday(newUploadsToday);
        user.setCurrentStorageUsedMb(newStorageMb);
        user.setLastUploadAt(LocalDateTime.now());
    }

    private long bytesToMb(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
