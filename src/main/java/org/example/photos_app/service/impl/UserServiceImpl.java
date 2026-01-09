package org.example.photos_app.service.impl;
//
import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.model.enums.UserRole;
import org.example.photos_app.repository.SubscriptionPackageRepository;
import org.example.photos_app.repository.UserRepository;
import org.example.photos_app.service.SubscriptionPackageService;
import org.example.photos_app.service.UserActionLogService;
import org.example.photos_app.service.UserService;
import org.example.photos_app.service.strategy.UsageLimitStrategy;
import org.example.photos_app.service.strategy.UsageLimitStrategyFactory;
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

//STRATEGY - usage limits per package (each limit strategy has different rules, we are plugging all of them
//in the code instead of writing if statements - updateuserusageonupload

//ADAPTER PATTERN - UserServiceImpl acts as an Adapter between User and Spring Security’s UserDetails.
//TRANSACTION SCRIPT - if everything in the method succeeds then commit if not then rollback
//FACTORY - decides what strategy user gets and hides the logic from the rest of the application - updateuserusageonupload

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final UserActionLogService userActionLogService;
    private final PasswordEncoder passwordEncoder;
    private final SubscriptionPackageService subscriptionPackageService;
    private final SubscriptionPackageRepository subscriptionPackageRepository;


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

//    @Override
//    @Transactional(readOnly = true)
//    public Optional<User> findById(Long id) {
//        return userRepository.findById(id);
//    }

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
//        user.setLastPackageChangeAt(LocalDateTime.now());

        User saved = userRepository.save(user);

        userActionLogService.log(
                saved,
                UserActionType.REGISTER,
                "Local registration with package " + (pack != null ? pack.getName() : "NONE")
        );

        return saved;
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void changeUserPackage(User user, SubscriptionPackage newPackage) {
        if (newPackage.equals(user.getSubscriptionPackage())
                || newPackage.equals(user.getRequestedSubscriptionPackage())) {
            throw new IllegalStateException("You are already on this package or it is already requested.");
        }

        if (user.getLastPackageChangeAt() != null &&
                user.getLastPackageChangeAt().toLocalDate().isEqual(LocalDate.now())) {
            throw new IllegalStateException("You can change package only once per day.");
        }

        LocalDateTime effectiveFrom = LocalDate.now()
                .plusDays(1)
                .atStartOfDay();

        user.setRequestedSubscriptionPackage(newPackage);
        user.setRequestedPackageEffectiveDate(effectiveFrom);
        user.setLastPackageChangeAt(LocalDateTime.now());

        userRepository.save(user);

        userActionLogService.log(
                user,
                UserActionType.CHANGE_PACKAGE,
                "Requested change to package " + newPackage.getName()
                        + " effective from " + effectiveFrom
        );
    }

    @Override
    public void updateUserUsageOnUpload(User user, double photoSizeBytes) {
        SubscriptionPackage pack = user.getSubscriptionPackage();

        UsageLimitStrategy strategy = UsageLimitStrategyFactory.forPackage(pack);

        strategy.validateAndUpdateUsage(user, photoSizeBytes);

        userRepository.save(user);

        userActionLogService.log(
                user,
                UserActionType.UPLOAD_PHOTO,
                "Uploaded photo, size=" + bytesToMb(photoSizeBytes) + " MB");
    }

    @Override
    public User handleOAuthLogin(String registrationId, String email, String displayName, String providerUserId) {

        AuthProvider provider = switch (registrationId) {
            case "google" -> AuthProvider.GOOGLE;
            case "github" -> AuthProvider.GITHUB;
            default -> AuthProvider.LOCAL;
        };

        Optional<User> existingOpt = userRepository.findByEmail(email);
        if (existingOpt.isPresent()) {
            User existing = existingOpt.get();
            existing.setAuthProvider(provider);
            existing.setProviderUserId(providerUserId);
            return userRepository.save(existing);
        }
        SubscriptionPackage defaultPack = subscriptionPackageService
                .findByName("FREE")
                .orElseThrow(() -> new IllegalStateException("Default FREE package not found"));

        User user = new User();
        user.setEmail(email);
        user.setDisplayName(displayName != null ? displayName : email);
        user.setAuthProvider(provider);
        user.setProviderUserId(providerUserId);
        user.setRole(UserRole.USER);
        user.setSubscriptionPackage(defaultPack);
        user.setCurrentStorageUsedMb(0L);
        user.setUploadsToday(0);
        user.setLastPackageChangeAt(LocalDateTime.now());

        User saved = userRepository.save(user);

        userActionLogService.log(
                saved,
                UserActionType.REGISTER,
                "OAuth2 registration with provider " + provider);
        return saved;
    }

    private double bytesToMb(double bytes) {
        return bytes / (1024 * 1024);
    }

    @Override
    public void applyScheduledPackageChanges() {
        LocalDateTime now = LocalDateTime.now();

        List<User> usersToUpdate = userRepository.findReadyForPackageActivation(now);

        for (User user : usersToUpdate) {
            SubscriptionPackage newPack = user.getRequestedSubscriptionPackage();

            user.setSubscriptionPackage(newPack);
            user.setRequestedSubscriptionPackage(null);
            user.setRequestedPackageEffectiveDate(null);

            userRepository.save(user);

            userActionLogService.log(
                    user,
                    UserActionType.CHANGE_PACKAGE,
                    "Scheduled package change applied to " + newPack.getName());
        }
    }
    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void adminUpdateUserPackage(Long userId, Long packageId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        SubscriptionPackage pack = subscriptionPackageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        user.setSubscriptionPackage(pack);

        userRepository.save(user);
    }

    @Override
    public User normalizeDailyUsage(User user) {
        if (user.getLastUploadAt() == null) return user;

        if (!user.getLastUploadAt().toLocalDate().isEqual(LocalDate.now())) {
            user.setUploadsToday(0);
            userRepository.save(user);
        }
        return user;
    }



}
