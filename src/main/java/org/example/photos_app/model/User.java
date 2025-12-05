package org.example.photos_app.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserRole;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = true)
    private String passwordHash;

    @Column(nullable = false)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthProvider authProvider; // local,google, github

    private String providerUserId;

    @ManyToOne
    @JoinColumn(name = "subscription_package_id")
    private SubscriptionPackage subscriptionPackage;

    private Long currentStorageUsedMb;
    private Integer uploadsToday;
    private LocalDateTime lastUploadAt;

    private LocalDateTime lastPackageChangeAt;

//
//    @ManyToOne
//    @JoinColumn(name = "requested_subscription_package_id")
//    private SubscriptionPackage requestedSubscriptionPackage;
//
//    private LocalDateTime requestedPackageEffectiveDate;
}
