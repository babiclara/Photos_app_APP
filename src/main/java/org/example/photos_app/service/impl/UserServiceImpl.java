package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.model.UserActionLog;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserRole;
import org.example.photos_app.repository.UserActionLogRepository;
import org.example.photos_app.repository.UserRepository;
import org.example.photos_app.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserActionLogRepository userActionLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User registerLocalUser(String displayName,
                                  String email,
                                  String rawPassword,
                                  SubscriptionPackage pack) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already in use.");
        }

        User user = new User();
        user.setDisplayName(displayName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setAuthProvider(AuthProvider.LOCAL);
        user.setRole(UserRole.USER);
        user.setSubscriptionPackage(pack);

        user.setUploadsToday(0);
        user.setCurrentStorageUsedMb(0L);
        user.setLastPackageChangeAt(LocalDateTime.now());

        User saved = userRepository.save(user);

        logAction(saved, UserActionType.REGISTER,
                "Local registration with package " + (pack != null ? pack.getName() : "NONE"));

        return saved;
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void changeUserPackage(User user, SubscriptionPackage newPackage) {
        if (user == null || newPackage == null) {
            throw new IllegalArgumentException("User and new package must not be null.");
        }

        if (user.getLastPackageChangeAt() != null &&
                user.getLastPackageChangeAt().toLocalDate().isEqual(LocalDate.now())) {
            throw new IllegalStateException("You can change package only once per day.");
        }

        user.setSubscriptionPackage(newPackage);
        user.setLastPackageChangeAt(LocalDateTime.now());

        userRepository.save(user);

        logAction(user, UserActionType.CHANGE_PACKAGE,
                "Changed package to " + newPackage.getName());
    }

    @Override
    public void updateUserUsageOnUpload(User user, long photoSizeBytes) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }

        SubscriptionPackage pack = user.getSubscriptionPackage();
        if (pack == null) {
            throw new IllegalStateException("User has no subscription package.");
        }

        if (user.getLastUploadAt() != null &&
                !user.getLastUploadAt().toLocalDate().isEqual(LocalDate.now())) {
            user.setUploadsToday(0);
        }

        long photoSizeMb = bytesToMb(photoSizeBytes);

        Integer uploadsToday = user.getUploadsToday() != null ? user.getUploadsToday() : 0;
        long currentStorageMb = user.getCurrentStorageUsedMb() != null ? user.getCurrentStorageUsedMb() : 0L;

        int newUploadsToday = uploadsToday + 1;
        long newStorageMb = currentStorageMb + photoSizeMb;

        if (pack.getMaxPhotoSizeMb() != null && photoSizeMb > pack.getMaxPhotoSizeMb()) {
            throw new IllegalStateException("Photo is larger than allowed for your package.");
        }

        if (pack.getMaxDailyUploads() != null && newUploadsToday > pack.getMaxDailyUploads()) {
            throw new IllegalStateException("You exceeded the daily upload limit.");
        }

        if (pack.getMaxTotalStorageMb() != null && newStorageMb > pack.getMaxTotalStorageMb()) {
            throw new IllegalStateException("You exceeded the total storage limit.");
        }

        user.setUploadsToday(newUploadsToday);
        user.setCurrentStorageUsedMb(newStorageMb);
        user.setLastUploadAt(LocalDateTime.now());

        userRepository.save(user);

        logAction(user, UserActionType.UPLOAD_PHOTO,
                "Uploaded photo, size=" + photoSizeMb + " MB");
    }

    private long bytesToMb(long bytes) {
        return bytes / (1024 * 1024);
    }

    private void logAction(User user, UserActionType actionType, String description) {
        UserActionLog log = new UserActionLog();
        log.setUser(user);
        log.setActionType(actionType);
        log.setDescription(description);
        log.setTimestamp(LocalDateTime.now());
        log.setIpAddress(null);

        userActionLogRepository.save(log);
    }
}
