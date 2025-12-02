package org.example.photos_app.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.photos_app.model.enums.ImageFormat;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "photos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Column(length = 500)
    private String description;

    private LocalDateTime uploadDateTime;

    @Column(nullable = false)
    private String originalFilePath;

    private String processedFilePath;

    private Long sizeBytes;
    private Integer width;
    private Integer height;

    @Enumerated(EnumType.STRING)
    private ImageFormat format;

    @Column(length = 1000)
    private String appliedFilters;

    @ManyToMany
    @JoinTable(
            name = "photo_hashtags",
            joinColumns = @JoinColumn(name = "photo_id"),
            inverseJoinColumns = @JoinColumn(name = "hashtag_id")
    )
    private Set<Hashtag> hashtags;
}
