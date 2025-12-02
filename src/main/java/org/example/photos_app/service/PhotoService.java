package org.example.photos_app.service;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface PhotoService {

    Photo save(Photo photo);

    Page<Photo> getLatestPhotos(Pageable pageable);

    Page<Photo> getPhotosByOwner(User owner, Pageable pageable);

    Page<Photo> search(
            Long minSizeBytes,
            Long maxSizeBytes,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );
}
