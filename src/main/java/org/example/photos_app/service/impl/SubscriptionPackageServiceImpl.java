package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.SubscriptionPackage;
import org.example.photos_app.repository.SubscriptionPackageRepository;
import org.example.photos_app.service.SubscriptionPackageService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionPackageServiceImpl implements SubscriptionPackageService {

    private final SubscriptionPackageRepository subscriptionPackageRepository;

    @Override
    public List<SubscriptionPackage> findAll() {
        return subscriptionPackageRepository.findAll();
    }

    @Override
    public Optional<SubscriptionPackage> findByName(String name) {
        return subscriptionPackageRepository.findByName(name);
    }

    @Override
    public SubscriptionPackage save(SubscriptionPackage pack) {
        return subscriptionPackageRepository.save(pack);
    }

//    @Override
//    public Optional<SubscriptionPackage> findById(Long id) {
//        return subscriptionPackageRepository.findById(id);
//    }

}
