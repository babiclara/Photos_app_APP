package org.example.photos_app.service.impl;
//
import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.User;
import org.example.photos_app.service.CurrentUserService;
import org.example.photos_app.service.UserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

//ADAPTER - adapts OAuth2 and local authentication into a User model
//FACADE - hides the complexity of the auth functions behind a api that use controllers


@Service
@RequiredArgsConstructor
public class CurrentUserServiceImpl implements CurrentUserService {

    private final UserService userService;

    @Override
    public User getRequiredCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("No authenticated user");
        }

        if (auth instanceof OAuth2AuthenticationToken oauthToken) {
            return resolveOAuth2User(oauthToken);
        }

        if (auth.getPrincipal() instanceof UserDetails userDetails) {
            String email = userDetails.getUsername();
            return userService.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("User not found: " + email));
        }

        throw new IllegalStateException("Unsupported authentication type: " + auth.getClass());
    }

    @Override
    public boolean isCurrentUserAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;

        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private User resolveOAuth2User(OAuth2AuthenticationToken oauthToken) {

        OAuth2User oAuth2User = oauthToken.getPrincipal();
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();

        String email;
        String displayName;

        if ("google".equals(registrationId)) {
            email = oAuth2User.getAttribute("email");
            displayName = oAuth2User.getAttribute("name");

        } else if ("github".equals(registrationId)) {
            email = oAuth2User.getAttribute("email");
            String login = oAuth2User.getAttribute("login");

            if (email == null && login != null) {
                email = login + "@github.local";
            }

            displayName = oAuth2User.getAttribute("name");
            if (displayName == null) {
                displayName = login;
            }

        } else {
            throw new IllegalStateException("Unsupported OAuth2 provider: " + registrationId);
        }

        if (email == null) {
            throw new IllegalStateException("Cannot determine email for OAuth2 user");
        }

        String providerUserId = oAuth2User.getName();

        return userService.handleOAuthLogin(
                registrationId,
                email,
                displayName,
                providerUserId
        );
    }

}
