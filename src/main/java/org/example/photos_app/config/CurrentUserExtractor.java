package org.example.photos_app.config;
//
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

        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            String email = userDetails.getUsername();
            return userService.findByEmail(email).orElse(null);
        }

        if (authentication instanceof OAuth2AuthenticationToken oauth) {
            OAuth2User oAuth2User = oauth.getPrincipal();
            if (oAuth2User == null) {
                return null;
            }

            String registrationId = oauth.getAuthorizedClientRegistrationId();
            String email;
            String displayName;

            switch (registrationId) {
                case "google" -> {
                    email = oAuth2User.getAttribute("email");
                    displayName = oAuth2User.getAttribute("name");
                }
                case "github" -> {
                    String ghEmail = oAuth2User.getAttribute("email");
                    String login = oAuth2User.getAttribute("login");

                    email = (ghEmail != null) ? ghEmail : login + "@github.local";
                    displayName = oAuth2User.getAttribute("name");
                    if (displayName == null) {
                        displayName = login;
                    }
                }
                default -> {
                    return null;
                }
            }

            if (email == null) {
                return null;
            }

            String providerUserId = oAuth2User.getName();
            return userService.handleOAuthLogin(
                    registrationId,
                    email,
                    displayName,
                    providerUserId
            );
        }

        return null;
    }

}