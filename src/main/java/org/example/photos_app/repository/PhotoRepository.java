package org.example.photos_app.repository;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {

    List<Photo> findTop10ByOrderByUploadDateTimeDesc();

    Page<Photo> findAllByOrderByUploadDateTimeDesc(Pageable pageable);

    Page<Photo> findByOwnerOrderByUploadDateTimeDesc(User owner, Pageable pageable);

    Page<Photo> findBySizeBytesBetweenAndUploadDateTimeBetween(
            long minSize,
            long maxSize,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );
}
