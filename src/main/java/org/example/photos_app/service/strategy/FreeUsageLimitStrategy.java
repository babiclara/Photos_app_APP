package org.example.photos_app.service.strategy;

// STRATEGY DESIGN PATTERN

import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FreeUsageLimitStrategy implements UsageLimitStrategy {

    @Override
    public void validateAndUpdateUsage(User user, long photoSizeBytes) {
        SubscriptionPackage pack = user.getSubscriptionPackage();
        if (pack == null) {
            throw new IllegalStateException("User has no subscription package.");
        }

        // reset daily counter if last upload was on a different day
        if (user.getLastUploadAt() != null &&
                !user.getLastUploadAt().toLocalDate().isEqual(LocalDate.now())) {
            user.setUploadsToday(0);
        }

        long photoSizeMb = bytesToMb(photoSizeBytes);

        int uploadsToday = user.getUploadsToday() != null ? user.getUploadsToday() : 0;
        long currentStorageMb = user.getCurrentStorageUsedMb() != null ? user.getCurrentStorageUsedMb() : 0L;

        int newUploadsToday = uploadsToday + 1;
        long newStorageMb = currentStorageMb + photoSizeMb;

        // PER-PHOTO SIZE LIMIT
        if (pack.getMaxPhotoSizeMb() != null && photoSizeMb > pack.getMaxPhotoSizeMb()) {
            throw new IllegalStateException("Photo is larger than allowed for your package.");
        }

        // DAILY UPLOAD COUNT LIMIT
        if (pack.getMaxDailyUploads() != null && newUploadsToday > pack.getMaxDailyUploads()) {
            throw new IllegalStateException("You exceeded the daily upload limit.");
        }

        // TOTAL STORAGE LIMIT
        if (pack.getMaxTotalStorageMb() != null && newStorageMb > pack.getMaxTotalStorageMb()) {
            throw new IllegalStateException("You exceeded the total storage limit.");
        }

        // update counters
        user.setUploadsToday(newUploadsToday);
        user.setCurrentStorageUsedMb(newStorageMb);
        user.setLastUploadAt(LocalDateTime.now());
    }

    protected long bytesToMb(long bytes) {
        return bytes / (1024L * 1024L);
    }
}
