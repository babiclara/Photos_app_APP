package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.model.enums.UserRole;
import org.example.photos_app.repository.UserRepository;
import org.example.photos_app.service.UserActionLogService;
import org.example.photos_app.service.UserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final UserActionLogService userActionLogService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email));

        GrantedAuthority authority =
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                List.of(authority)
        );
    }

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

        userActionLogService.log(
                saved,
                UserActionType.REGISTER,
                "Local registration with package " + (pack != null ? pack.getName() : "NONE"),
                null
        );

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

        userActionLogService.log(
                user,
                UserActionType.CHANGE_PACKAGE,
                "Changed package to " + newPackage.getName(),
                null
        );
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

        userActionLogService.log(
                user,
                UserActionType.UPLOAD_PHOTO,
                "Uploaded photo, size=" + photoSizeMb + " MB",
                null
        );
    }

    private long bytesToMb(long bytes) {
        return bytes / (1024 * 1024);
    }
}
