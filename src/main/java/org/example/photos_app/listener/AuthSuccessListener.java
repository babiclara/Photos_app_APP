package org.example.photos_app.listener;
//
import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.service.UserActionLogService;
import org.example.photos_app.service.UserService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

//OBSERVER - spring security publishes the event (AuthenticationSuccessEvent) and
//listener subscribes to it (listens for it and reacts to it)

@Component
@RequiredArgsConstructor
public class AuthSuccessListener {

    private final UserService userService;
    private final UserActionLogService userActionLogService;

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {

        String email = event.getAuthentication().getName();

        userService.findByEmail(email).ifPresent(user -> {

//                    if (user.getRole() == UserRole.ADMIN) {
//                        return;
//                    }

                    userActionLogService.log(
                            user,
                            UserActionType.LOGIN,
                            "User logged in"
                    );
                }
        );
    }
}
