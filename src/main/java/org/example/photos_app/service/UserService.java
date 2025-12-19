package org.example.photos_app.service;

import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> findByEmail(String email);

    User registerLocalUser(String displayName, String email, String rawPassword, SubscriptionPackage pack);

    User save(User user);

//    Optional<User> findById(Long id);

    void changeUserPackage(User user, SubscriptionPackage newPackage);

    void updateUserUsageOnUpload(User user, double photoSizeBytes);

    User handleOAuthLogin(String registrationId, String email, String displayName, String providerUserId);

    void applyScheduledPackageChanges();

    List<User> findAllUsers();
    void adminUpdateUserPackage(Long userId, Long packageId);

    User normalizeDailyUsage(User user);
}
