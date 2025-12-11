package org.example.photos_app.util;

import org.example.photos_app.model.Photo;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class PhotoSearchHelper {

    private PhotoSearchHelper() {
    }

    public static boolean hasAnyFilter(String hashtag,
                                       String author,
                                       Long minSize,
                                       Long maxSize,
                                       Object from,
                                       Object to) {
        return hasText(hashtag)
                || hasText(author)
                || minSize != null
                || maxSize != null
                || from != null
                || to != null;
    }

    public static List<Photo> applyTextFilters(List<Photo> photos,
                                               String hashtag,
                                               String author) {

        return photos.stream()
                .filter(photo -> matchesHashtag(photo, hashtag))
                .filter(photo -> matchesAuthor(photo, author))
                .collect(Collectors.toList());
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean matchesHashtag(Photo photo, String hashtag) {
        if (!hasText(hashtag)) {
            return true;
        }

        String filter = hashtag.toLowerCase();

        String description = Objects.toString(photo.getDescription(), "").toLowerCase();

        String hashtagsField = "";
        try {
            hashtagsField = Objects.toString(photo.getHashtags(), "").toLowerCase();
        } catch (Exception ignored) {
        }

        return description.contains(filter) || hashtagsField.contains(filter);
    }

    private static boolean matchesAuthor(Photo photo, String author) {
        if (!hasText(author)) {
            return true;
        }

        String filter = author.toLowerCase();

        String ownerName = "";
        try {
            if (photo.getOwner() != null && photo.getOwner().getDisplayName() != null) {
                ownerName = photo.getOwner().getDisplayName().toLowerCase();
            }
        } catch (Exception ignored) {
        }

        return ownerName.contains(filter);
    }
}
