package org.example.photos_app.util;

import org.example.photos_app.model.Hashtag;
import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

//UNIT TEST - pure functions, no mocks needed

class PhotoSearchHelperTest {

    @Test
    @DisplayName("hasAnyFilter - false when all params empty")
    void hasAnyFilter_allEmpty() {
        boolean result = PhotoSearchHelper.hasAnyFilter(
                null, "", null, null, null, null);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("hasAnyFilter - true when hashtag provided")
    void hasAnyFilter_hashtagProvided() {
        boolean result = PhotoSearchHelper.hasAnyFilter(
                "sunset", null, null, null, null, null);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("applyTextFilters - filters by hashtag in tags")
    void applyTextFilters_filtersByHashtag() {
        Hashtag h1 = new Hashtag();
        h1.setTag("sunset");

        Hashtag h2 = new Hashtag();
        h2.setTag("mountain");

        Photo p1 = new Photo();
        p1.setHashtags(Set.of(h1));

        Photo p2 = new Photo();
        p2.setHashtags(Set.of(h2));

        List<Photo> result = PhotoSearchHelper.applyTextFilters(
                List.of(p1, p2), "#sunset", null);

        assertThat(result).hasSize(1).contains(p1);
    }

    @Test
    @DisplayName("applyTextFilters - filters by author display name")
    void applyTextFilters_filtersByAuthor() {
        User u1 = new User();
        u1.setDisplayName("Alice");
        u1.setEmail("alice@example.com");

        User u2 = new User();
        u2.setDisplayName("Bob");
        u2.setEmail("bob@example.com");

        Photo p1 = new Photo();
        p1.setOwner(u1);

        Photo p2 = new Photo();
        p2.setOwner(u2);

        List<Photo> result = PhotoSearchHelper.applyTextFilters(
                List.of(p1, p2), null, "alice");

        assertThat(result).hasSize(1).contains(p1);
    }

    @Test
    @DisplayName("applyTextFilters - no filters returns all candidates")
    void applyTextFilters_noFiltersReturnsAll() {
        Photo p1 = new Photo();
        Photo p2 = new Photo();

        List<Photo> result = PhotoSearchHelper.applyTextFilters(
                List.of(p1, p2), null, null);

        assertThat(result).hasSize(2);
    }
}
