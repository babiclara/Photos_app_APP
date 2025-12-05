package org.example.photos_app.service;

import org.example.photos_app.model.SubscriptionPackage;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPackageService {

    List<SubscriptionPackage> findAll();

    Optional<SubscriptionPackage> findByName(String name);

    SubscriptionPackage save(SubscriptionPackage pack);

//    Optional<SubscriptionPackage> findById(Long id);

}
