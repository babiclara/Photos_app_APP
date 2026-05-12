package org.example.photos_app.controller;

import org.example.photos_app.config.SecurityConfig;
import org.example.photos_app.model.User;
import org.example.photos_app.service.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//UI TEST - loads only the MVC slice with MockMvc, mocks all services

@WebMvcTest(controllers = {PhotoController.class, HomeController.class})
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class PhotoUiTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private PhotoService photoService;
    @MockitoBean private ImageProcessingService imageProcessingService;
    @MockitoBean private UserActionLogService userActionLogService;
    @MockitoBean private CurrentUserService currentUserService;
    @MockitoBean private UserService userService;

    @Test
    @DisplayName("UI - GET / returns 200 and renders index view")
    void getHome_returnsIndexView() throws Exception {
        when(photoService.getLatestPhotos(any()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("page"));
    }

    @Test
    @DisplayName("UI - /photos/all is public and renders latest view")
    void getPhotosAll_renderedAndPublic() throws Exception {
        when(photoService.getLatestPhotos(any()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/photos/all"))
                .andExpect(status().isOk())
                .andExpect(view().name("photos/latest"))
                .andExpect(model().attribute("isSearch", false));
    }

    @Test
    @DisplayName("UI - /photos/my redirects to login when anonymous")
    void getMyPhotos_redirectsWhenAnonymous() throws Exception {
        mockMvc.perform(get("/photos/my"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "alice@example.com", roles = "USER")
    @DisplayName("UI - authenticated user sees my-photos template")
    void getMyPhotos_renderedForAuthUser() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setEmail("alice@example.com");
        user.setDisplayName("Alice");

        when(currentUserService.getRequiredCurrentUser()).thenReturn(user);
        when(photoService.getPhotosByOwner(any(), any()))
                .thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/photos/my"))
                .andExpect(status().isOk())
                .andExpect(view().name("photos/my-photos"))
                .andExpect(model().attributeExists("page"));
    }

    @Test
    @WithMockUser
    @DisplayName("UI - empty search redirects to /photos/all")
    void search_noFiltersRedirects() throws Exception {
        mockMvc.perform(get("/photos/search"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/photos/all"));
    }
}
