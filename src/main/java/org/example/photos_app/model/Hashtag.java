package org.example.photos_app.model;
//
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

//BUILDER - creates a java object in memory

@Entity
@Table(name = "hashtags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hashtag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String tag;

    @ManyToMany(mappedBy = "hashtags")
    private Set<Photo> photos;
}
