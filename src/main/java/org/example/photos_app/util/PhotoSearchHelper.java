package org.example.photos_app.util;

import org.example.photos_app.model.Hashtag;
import org.example.photos_app.model.Photo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public final class PhotoSearchHelper {

    private PhotoSearchHelper() {
    }

    public static boolean hasAnyFilter(String hashtag,
                                       String author,
                                       Long minSize,
                                       Long maxSize,
                                       LocalDateTime from,
                                       LocalDateTime to) {

        return (hashtag != null && !hashtag.isBlank())
                || (author != null && !author.isBlank())
                || minSize != null
                || maxSize != null
                || from != null
                || to != null;
    }

    public static List<Photo> applyTextFilters(List<Photo> candidates,
                                               String hashtag,
                                               String author) {

        String normalizedHashtag = normalizeHashtag(hashtag);
        String normalizedAuthor = normalize(author);

        return candidates.stream()
                .filter(photo -> matchesHashtag(photo, normalizedHashtag))
                .filter(photo -> matchesAuthor(photo, normalizedAuthor))
                .collect(Collectors.toList());
    }

    private static boolean matchesHashtag(Photo photo, String normalizedHashtag) {
        if (normalizedHashtag == null) {
            return true;
        }

        String description = normalize(photo.getDescription());
        boolean inDescription = description != null && description.contains(normalizedHashtag);

        boolean inHashtags = false;
        if (photo.getHashtags() != null && !photo.getHashtags().isEmpty()) {
            inHashtags = photo.getHashtags().stream()
                    .map(Hashtag::getTag)
                    .filter(Objects::nonNull)
                    .map(PhotoSearchHelper::normalize)
                    .anyMatch(tag -> tag != null && tag.contains(normalizedHashtag));
        }

        return inDescription || inHashtags;
    }

    private static boolean matchesAuthor(Photo photo, String normalizedAuthor) {
        if (normalizedAuthor == null) {
            return true;
        }

        if (photo.getOwner() == null) {
            return false;
        }

        String displayName = normalize(photo.getOwner().getDisplayName());
        String email = normalize(photo.getOwner().getEmail());

        return (displayName != null && displayName.contains(normalizedAuthor))
                || (email != null && email.contains(normalizedAuthor));
    }

    private static String normalizeHashtag(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        }
        return normalize(trimmed);
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
