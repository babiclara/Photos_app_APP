package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.Hashtag;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.repository.HashtagRepository;
import org.example.photos_app.repository.PhotoRepository;
import org.example.photos_app.service.PhotoService;
import org.example.photos_app.service.StorageService;
import org.example.photos_app.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private final PhotoRepository photoRepository;
    private final StorageService storageService;
    private final UserService userService;
    private final HashtagRepository hashtagRepository;

    @Override
    public Photo uploadPhoto(User owner,
                             MultipartFile file,
                             String description,
                             String rawHashtags,
                             String format,
                             String resizeOption) throws IOException {

        long sizeBytes = file.getSize();

        userService.updateUserUsageOnUpload(owner, sizeBytes);

        String storedFilename = storageService.saveFile(file, format, resizeOption);

        Photo photo = new Photo();
        photo.setOwner(owner);
        photo.setOriginalFilePath(storedFilename);
        photo.setFilename(storedFilename);
        photo.setOriginalFilename(file.getOriginalFilename());
        photo.setSizeBytes(sizeBytes);
        photo.setUploadDateTime(LocalDateTime.now());
        photo.setDescription(description);

        photo.setHashtags(parseAndResolveHashtags(rawHashtags));

        return photoRepository.save(photo);
    }

    private Set<Hashtag> parseAndResolveHashtags(String rawHashtags) {
        if (rawHashtags == null || rawHashtags.isBlank()) {
            return Collections.emptySet();
        }

        return Arrays.stream(rawHashtags.split("[,\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .map(tag -> tag.startsWith("#") ? tag.substring(1) : tag)
                .map(String::toLowerCase)
                .distinct()
                .map(this::findOrCreateTag)
                .collect(Collectors.toSet());
    }

    private Hashtag findOrCreateTag(String tagValue) {
        return hashtagRepository.findByTag(tagValue)
                .orElseGet(() -> {
                    Hashtag h = new Hashtag();
                    h.setTag(tagValue);
                    return hashtagRepository.save(h);
                });
    }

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

        long safeMinSize = (minSizeBytes != null) ? minSizeBytes : 0L;
        long safeMaxSize = (maxSizeBytes != null) ? maxSizeBytes : Long.MAX_VALUE;

        LocalDateTime safeFrom = (from != null)
                ? from
                : LocalDateTime.of(1970, 1, 1, 0, 0);

        LocalDateTime safeTo = (to != null)
                ? to
                : LocalDateTime.of(3000, 1, 1, 0, 0);

        return photoRepository.findBySizeBytesBetweenAndUploadDateTimeBetween(
                safeMinSize,
                safeMaxSize,
                safeFrom,
                safeTo,
                pageable
        );
    }

    @Override
    public void updatePhotoDetails(Long photoId,
                                   User currentUser,
                                   String description,
                                   String rawHashtags,
                                   boolean isAdmin) {

        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new IllegalArgumentException("Photo not found"));

        boolean isOwner = photo.getOwner() != null
                && photo.getOwner().getId().equals(currentUser.getId());

        if (!isOwner && !isAdmin) {
            throw new IllegalStateException("You are not allowed to edit this photo.");
        }

        photo.setDescription(description);
        photo.setHashtags(parseAndResolveHashtags(rawHashtags));

        photoRepository.save(photo);
    }

    @Override
    public Photo getById(Long id) {
        return photoRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Photo not found: " + id));
    }

    @Override
    public void deletePhoto(Long photoId, User currentUser, boolean isAdmin) {

        Photo photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new IllegalArgumentException("Photo not found"));

        boolean isOwner = photo.getOwner() != null
                && photo.getOwner().getId().equals(currentUser.getId());

//        if (!isOwner && !isAdmin) {
//            throw new IllegalStateException("You are not allowed to delete this photo.");
//        }

        if (photo.getOriginalFilePath() != null) {
            Path path = Paths.get(photo.getOriginalFilePath());

            if (!path.isAbsolute() && path.getParent() == null) {
                path = Paths.get("uploads").resolve(path);
            }

            try {
                Files.deleteIfExists(path);
            } catch (Exception e) {
                System.err.println("Failed to delete file: " + path);
            }
        }

        photoRepository.delete(photo);
    }

}
