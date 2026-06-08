package org.example.photos_app.service;

import org.example.photos_app.model.Photo;
import org.example.photos_app.model.User;
import org.example.photos_app.repository.PhotoRepository;
import org.example.photos_app.service.impl.PhotoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

//UNIT TEST - isolates PhotoServiceImpl with mocked collaborators

@ExtendWith(MockitoExtension.class)
class PhotoServiceImplTest {

//means Mockito builds the real service but injects the fake dependencies.
    @Mock private PhotoRepository photoRepository;
    @Mock private StorageService storageService;
    @Mock private UserService userService;
    @Mock private HashtagService hashtagService;

    @InjectMocks
    private PhotoServiceImpl photoService;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setEmail("test@example.com");
        owner.setDisplayName("Test User");
    }

    @Test
    @DisplayName("uploadPhoto - saves photo and returns it on happy path")
    void uploadPhoto_savesAndReturnsPhoto() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", new byte[1024]);

        when(storageService.saveFile(any(), anyString(), anyString()))
                .thenReturn("stored.jpg");
        when(hashtagService.findOrCreateAll(anyList()))
                .thenReturn(Collections.emptySet());
        when(photoRepository.save(any(Photo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Photo result = photoService.uploadPhoto(
                owner, file, "desc", "#tag1 #tag2", "ORIGINAL", "ORIGINAL");

        assertThat(result).isNotNull();
        assertThat(result.getOwner()).isEqualTo(owner);
        assertThat(result.getDescription()).isEqualTo("desc");
        assertThat(result.getOriginalFilename()).isEqualTo("test.jpg");
        verify(userService).updateUserUsageOnUpload(eq(owner), eq(1024.0));
        verify(photoRepository).save(any(Photo.class));
    }

    @Test
    @DisplayName("getById - throws IllegalStateException when photo missing")
    void getById_throwsWhenNotFound() {
        when(photoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> photoService.getById(999L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Photo not found");
    }

    @Test
    @DisplayName("updatePhotoDetails - blocks edit by non-owner non-admin")
    void updatePhotoDetails_blocksUnauthorizedUser() {
        Photo photo = new Photo();
        photo.setId(10L);
        photo.setOwner(owner);

        User intruder = new User();
        intruder.setId(2L);

        when(photoRepository.findById(10L)).thenReturn(Optional.of(photo));

        assertThatThrownBy(() ->
                photoService.updatePhotoDetails(10L, intruder, "new", "#tag", false))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not allowed");

        verify(photoRepository, never()).save(any());
    }

    @Test
    @DisplayName("updatePhotoDetails - admin can edit any photo")
    void updatePhotoDetails_adminAllowed() {
        Photo photo = new Photo();
        photo.setId(10L);
        photo.setOwner(owner);

        User someAdmin = new User();
        someAdmin.setId(99L);

        when(photoRepository.findById(10L)).thenReturn(Optional.of(photo));
        when(hashtagService.findOrCreateAll(anyList()))
                .thenReturn(Collections.emptySet());

        photoService.updatePhotoDetails(10L, someAdmin, "updated", "#x", true);

        assertThat(photo.getDescription()).isEqualTo("updated");
        verify(photoRepository).save(photo);
    }

    @Test
    @DisplayName("deletePhoto - removes record from DB")
    void deletePhoto_removesFromRepository() {
        Photo photo = new Photo();
        photo.setId(7L);
        photo.setOwner(owner);
        photo.setOriginalFilePath(null);

        when(photoRepository.findById(7L)).thenReturn(Optional.of(photo));

        photoService.deletePhoto(7L, owner, false);

        verify(photoRepository).delete(photo);
    }
}
