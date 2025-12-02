package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.repository.PhotoRepository;
import org.example.photos_app.service.PhotoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private final PhotoRepository photoRepository;

    @Override
    public Photo save(Photo photo) {
        return photoRepository.save(photo);
    }

    @Override
    public Page<Photo> getLatestPhotos(Pageable pageable) {
        return photoRepository.findAllByOrderByUploadDateTimeDesc(pageable);
    }

    @Override
    public Page<Photo> getPhotosByOwner(User owner, Pageable pageable) {
        return photoRepository.findByOwnerOrderByUploadDateTimeDesc(owner, pageable);
    }

    @Override
    public Page<Photo> search(Long minSizeBytes,
                              Long maxSizeBytes,
                              LocalDateTime from,
                              LocalDateTime to,
                              Pageable pageable) {

        return photoRepository.findBySizeBytesBetweenAndUploadDateTimeBetween(
                minSizeBytes != null ? minSizeBytes : 0,
                maxSizeBytes != null ? maxSizeBytes : Long.MAX_VALUE,
                from != null ? from : LocalDateTime.MIN,
                to != null ? to : LocalDateTime.now(),
                pageable
        );
    }
}
