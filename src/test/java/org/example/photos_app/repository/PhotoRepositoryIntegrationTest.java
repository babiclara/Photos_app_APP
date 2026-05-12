package org.example.photos_app.repository;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.model.enums.AuthProvider;
import org.example.photos_app.model.enums.UserRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

//INTEGRATION TEST - in-memory H2 DB and a real JPA EntityManager

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:photos_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PhotoRepositoryIntegrationTest {

    @Autowired
    private PhotoRepository photoRepository;

    @Autowired
    private UserRepository userRepository;

    private User persistTestUser(String email) {
        User u = new User();
        u.setEmail(email);
        u.setDisplayName("Owner " + email);
        u.setRole(UserRole.USER);
        u.setAuthProvider(AuthProvider.LOCAL);
        u.setUploadsToday(0);
        u.setCurrentStorageUsedMb(0);
        return userRepository.save(u);
    }

    private Photo persistPhoto(User owner, long size, LocalDateTime uploaded) {
        Photo p = new Photo();
        p.setOwner(owner);
        p.setFilename("file.jpg");
        p.setOriginalFilePath("file.jpg");
        p.setOriginalFilename("file.jpg");
        p.setSizeBytes(size);
        p.setUploadDateTime(uploaded);
        return photoRepository.save(p);
    }

    @Test
    @DisplayName("Repo - findAllByOrderByUploadDateTimeDesc returns newest first")
    void findAllByOrderByUploadDateTimeDesc_newestFirst() {
        User u = persistTestUser("a@a.com");
        persistPhoto(u, 100L, LocalDateTime.now().minusHours(2));
        persistPhoto(u, 200L, LocalDateTime.now().minusHours(1));
        Photo newest = persistPhoto(u, 300L, LocalDateTime.now());

        Page<Photo> page = photoRepository.findAllByOrderByUploadDateTimeDesc(
                PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(3);
        assertThat(page.getContent().get(0).getId()).isEqualTo(newest.getId());
    }

    @Test
    @DisplayName("Repo - findByOwner only returns that owner's photos")
    void findByOwner_onlyReturnsOwnerPhotos() {
        User u1 = persistTestUser("u1@a.com");
        User u2 = persistTestUser("u2@a.com");

        persistPhoto(u1, 100L, LocalDateTime.now());
        persistPhoto(u2, 200L, LocalDateTime.now());
        persistPhoto(u1, 300L, LocalDateTime.now());

        Page<Photo> page = photoRepository.findByOwnerOrderByUploadDateTimeDesc(
                u1, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent()).allMatch(p -> p.getOwner().getId().equals(u1.getId()));
    }

    @Test
    @DisplayName("Repo - findBySize+Date filters correctly")
    void findBySizeAndDate_filtersCorrectly() {
        User u = persistTestUser("filter@a.com");
        LocalDateTime now = LocalDateTime.now();

        persistPhoto(u, 100L, now.minusDays(5));
        persistPhoto(u, 500L, now.minusDays(1));
        persistPhoto(u, 5000L, now.minusDays(1));

        Page<Photo> page = photoRepository.findBySizeBytesBetweenAndUploadDateTimeBetween(
                200L, 1000L,
                now.minusDays(2), now,
                PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getSizeBytes()).isEqualTo(500L);
    }
}