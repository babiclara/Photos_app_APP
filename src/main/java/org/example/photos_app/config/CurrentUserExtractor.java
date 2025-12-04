package org.example.photos_app.config;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.User;
import org.example.photos_app.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class CurrentUserExtractor {

    private final UserService userService;

    @ModelAttribute("currentUser")
    public User extractCurrentUser(Authentication authentication, Model model) {

        if (authentication == null) {
            return null;
        }

        String email = null;

        if (authentication.getPrincipal() instanceof UserDetails userDetails) {
            email = userDetails.getUsername();
        }

        if (authentication instanceof OAuth2AuthenticationToken oauth) {

            OAuth2User oAuth2User = oauth.getPrincipal();
            String provider = oauth.getAuthorizedClientRegistrationId();

            if ("google".equals(provider)) {
                email = oAuth2User.getAttribute("email");
            }

            if ("github".equals(provider)) {
                email = oAuth2User.getAttribute("email");

                if (email == null) {
                    String login = oAuth2User.getAttribute("login");
                    email = login + "@github.local";
                }
            }
        }

        if (email != null) {
            return userService.findByEmail(email).orElse(null);
        }

        return null;
    }
}
