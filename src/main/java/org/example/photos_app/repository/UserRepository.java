package org.example.photos_app.repository;

import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//REPOSITORY PATTERN

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByAuthProviderAndProviderUserId(AuthProvider authProvider, String providerUserId);

//
//    @Query("SELECT u FROM User u WHERE u.requestedSubscriptionPackage IS NOT NULL AND u.requestedPackageEffectiveDate <= :now")
//    List<User> findReadyForPackageActivation(LocalDateTime now);

}
