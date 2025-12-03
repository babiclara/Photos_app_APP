package org.example.photos_app.service.strategy;

import org.example.photos_app.model.User;

public class GoldUsageLimitStrategy extends FreeUsageLimitStrategy {
    @Override
    public void validateAndUpdateUsage(User user, long photoSizeBytes) {
        super.validateAndUpdateUsage(user, photoSizeBytes);
    }
}
