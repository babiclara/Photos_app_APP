package org.example.photos_app.service.strategy;

import org.example.photos_app.model.User;

public interface UsageLimitStrategy {

    void validateAndUpdateUsage(User user, double photoSizeBytes);
}
