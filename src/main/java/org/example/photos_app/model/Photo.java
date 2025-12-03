package org.example.photos_app.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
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

    // who uploaded the photo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    // *** NEW: path on disk (DB column original_file_path, NOT NULL) ***
    @Column(name = "original_file_path", nullable = false)
    private String originalFilePath;

    // stored filename on disk (UUID_...)
    @Column(nullable = false)
    private String filename;

    // original filename from user’s computer
    @Column(name = "original_filename", nullable = false)
    private String originalFilename;

    // size in bytes
    @Column(name = "size_bytes", nullable = false)
    private Long sizeBytes;

    // when it was uploaded
    @Column(name = "upload_date_time", nullable = false)
    private LocalDateTime uploadDateTime;

    @ManyToMany
    @JoinTable(
            name = "photo_hashtags",
            joinColumns = @JoinColumn(name = "photo_id"),
            inverseJoinColumns = @JoinColumn(name = "hashtag_id")
    )
    @Builder.Default
    private Set<Hashtag> hashtags = new HashSet<>();
}
