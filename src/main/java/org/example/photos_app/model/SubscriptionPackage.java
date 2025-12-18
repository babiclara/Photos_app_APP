package org.example.photos_app.model;

import jakarta.persistence.*;
import lombok.*;

//BUILDER

@Entity
@Table(name = "subscription_packages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private Integer maxDailyUploads;
    private Long maxTotalStorageMb;
    private Long maxPhotoSizeMb;
}
