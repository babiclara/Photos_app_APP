package org.example.photos_app.util;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

//FUNCTIONAL PROGRAMMING - pure functions and streams to reduce coupling

public final class PhotoFunctions {

    private PhotoFunctions() {
    }

    public static Predicate<Photo> hasMinSize(long minBytes) {
        return p -> p.getSizeBytes() != null && p.getSizeBytes() >= minBytes;
    }

    public static Predicate<Photo> uploadedAfter(LocalDateTime cutoff) {
        return p -> p.getUploadDateTime() != null && p.getUploadDateTime().isAfter(cutoff);
    }

    public static Predicate<Photo> ownedBy(Long userId) {
        return p -> p.getOwner() != null && userId.equals(p.getOwner().getId());
    }

    public static List<Photo> filter(List<Photo> photos, Predicate<Photo> predicate) {
        return photos.stream()
                .filter(predicate)
                .toList();
    }

    public static Map<String, Long> countPhotosPerOwner(List<Photo> photos) {
        return photos.stream()
                .filter(p -> p.getOwner() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getOwner().getDisplayName(),
                        Collectors.counting()));
    }

    public static long totalStorageBytes(List<Photo> photos) {
        return photos.stream()
                .map(Photo::getSizeBytes)
                .filter(s -> s != null)
                .mapToLong(Long::longValue)
                .sum();
    }

    public static String authorEmailOrDefault(Photo photo, String fallback) {
        return Optional.ofNullable(photo)
                .map(Photo::getOwner)
                .map(User::getEmail)
                .orElse(fallback);
    }

    public static <R> List<R> mapPhotos(List<Photo> photos, Function<Photo, R> mapper) {
        return photos.stream()
                .map(mapper)
                .collect(Collectors.toList());
    }

    public static <T> T reduce(List<Photo> photos, T identity, BiFunction<T, Photo, T> accumulator) {
        T result = identity;
        for (Photo p : photos) {
            result = accumulator.apply(result, p);
        }
        return result;
    }

    public static List<Photo> sortByUploadDateDesc(List<Photo> photos) {
        return photos.stream()
                .sorted(Comparator.comparing(Photo::getUploadDateTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }
}
