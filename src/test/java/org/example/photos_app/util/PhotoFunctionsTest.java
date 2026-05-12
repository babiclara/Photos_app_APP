package org.example.photos_app.util;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;

//UNIT TEST - functional programming helpers

class PhotoFunctionsTest {

    private Photo makePhoto(Long id, long size, LocalDateTime when, Long ownerId, String email) {
        User u = new User();
        u.setId(ownerId);
        u.setEmail(email);
        u.setDisplayName("User-" + ownerId);

        Photo p = new Photo();
        p.setId(id);
        p.setSizeBytes(size);
        p.setUploadDateTime(when);
        p.setOwner(u);
        return p;
    }

    @Test
    @DisplayName("FP - predicate composition filters correctly")
    void predicates_compose() {
        Photo big = makePhoto(1L, 5000, LocalDateTime.now(), 1L, "a@x.com");
        Photo small = makePhoto(2L, 100, LocalDateTime.now(), 1L, "a@x.com");

        Predicate<Photo> bigAndMine = PhotoFunctions.hasMinSize(1000)
                .and(PhotoFunctions.ownedBy(1L));

        List<Photo> result = PhotoFunctions.filter(List.of(big, small), bigAndMine);

        assertThat(result).containsExactly(big);
    }

    @Test
    @DisplayName("FP - groupBy counts photos per owner")
    void groupByOwner_counts() {
        Photo p1 = makePhoto(1L, 100, LocalDateTime.now(), 1L, "a@x.com");
        Photo p2 = makePhoto(2L, 100, LocalDateTime.now(), 1L, "a@x.com");
        Photo p3 = makePhoto(3L, 100, LocalDateTime.now(), 2L, "b@x.com");

        Map<String, Long> result = PhotoFunctions.countPhotosPerOwner(List.of(p1, p2, p3));

        assertThat(result).containsEntry("User-1", 2L);
        assertThat(result).containsEntry("User-2", 1L);
    }

    @Test
    @DisplayName("FP - totalStorageBytes sums sizes")
    void totalStorage_sums() {
        Photo p1 = makePhoto(1L, 100, LocalDateTime.now(), 1L, "a@x.com");
        Photo p2 = makePhoto(2L, 200, LocalDateTime.now(), 1L, "a@x.com");

        long total = PhotoFunctions.totalStorageBytes(List.of(p1, p2));

        assertThat(total).isEqualTo(300L);
    }

    @Test
    @DisplayName("FP - Optional chaining returns default when null")
    void authorEmailOrDefault_returnsFallback() {
        Photo p = new Photo();
        p.setOwner(null);

        String email = PhotoFunctions.authorEmailOrDefault(p, "anonymous");

        assertThat(email).isEqualTo("anonymous");
    }
}
