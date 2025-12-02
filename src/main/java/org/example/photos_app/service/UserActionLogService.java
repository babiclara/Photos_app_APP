package org.example.photos_app.service;

import org.example.photos_app.model.User;
import org.example.photos_app.model.UserActionLog;
import org.example.photos_app.model.enums.UserActionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserActionLogService {

    void log(User user, UserActionType actionType, String description, String ipAddress);

    Page<UserActionLog> getAllLogs(Pageable pageable);

    Page<UserActionLog> getLogsForUser(User user, Pageable pageable);
}
