package org.example.photos_app.service;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

//SINGLETON

public interface PhotoService {

    Photo uploadPhoto(User owner,
                      MultipartFile file,
                      String description,
                      String rawHashtags,
                      String format,
                      String resizeOption) throws IOException;

    Photo save(Photo photo);

    Page<Photo> getLatestPhotos(Pageable pageable);

    Page<Photo> getPhotosByOwner(User owner, Pageable pageable);

    //i can add here author and hashtag to avoid in-memory filtering
    Page<Photo> search(
            Long minSizeBytes,
            Long maxSizeBytes,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );

    void updatePhotoDetails(Long photoId,
                            User currentUser,
                            String description,
                            String rawHashtags,
                            boolean isAdmin);

    Photo getById(Long id);

    void deletePhoto(Long photoId, User currentUser, boolean isAdmin);

}
