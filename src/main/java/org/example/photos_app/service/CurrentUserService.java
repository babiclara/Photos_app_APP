package org.example.photos_app.service;

import org.example.photos_app.model.User;

public interface CurrentUserService {

    User getRequiredCurrentUser();

    boolean isCurrentUserAdmin();

}
