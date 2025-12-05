package org.example.photos_app.config;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.User;
import org.example.photos_app.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

//ADAPTER PATTERN - The method extractCurrentUser() adapts different authentication types
// (UserDetails, OAuth2AuthenticationToken, OAuth2User) into domain model User.

//DEPENDENCY INJECTION - private final UserService userService, injected via constructor (@RequiredArgsConstructor).

@ControllerAdvice
@RequiredArgsConstructor
public class CurrentUserExtractor {

    private final UserService userService;


    @ModelAttribute("currentUser")
    public User extractCurrentUser(Authentication authentication) {

        if (authentication == null) {
            return null;
        }

        String email = null;

        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        } else if (authentication instanceof OAuth2AuthenticationToken oauth) {
            OAuth2User oAuth2User = oauth.getPrincipal();
            String provider = oauth.getAuthorizedClientRegistrationId();

            email = switch (provider) {
                case "google" -> {
                    assert oAuth2User != null;
                    yield oAuth2User.getAttribute("email");
                }
                case "github" -> {
                    assert oAuth2User != null;
                    String ghEmail = oAuth2User.getAttribute("email");
                    if (ghEmail != null) yield ghEmail;
                    String login = oAuth2User.getAttribute("login");
                    yield login + "@github.local";
                }
                default -> null;
            };
        }

        return email == null
                ? null
                : userService.findByEmail(email).orElse(null);
    }

}
