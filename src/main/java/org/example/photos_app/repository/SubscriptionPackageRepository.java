package org.example.photos_app.repository;

import org.example.photos_app.model.SubscriptionPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

//REPOSITORY PATTERN

@Repository
public interface SubscriptionPackageRepository extends JpaRepository<SubscriptionPackage, Long> {

    Optional<SubscriptionPackage> findByName(String name);
}
