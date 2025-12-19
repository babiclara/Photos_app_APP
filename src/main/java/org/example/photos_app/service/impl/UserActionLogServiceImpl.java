package org.example.photos_app.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.photos_app.model.User;
import org.example.photos_app.model.UserActionLog;
import org.example.photos_app.model.enums.UserActionType;
import org.example.photos_app.repository.UserActionLogRepository;
import org.example.photos_app.service.UserActionLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

//DEPENDENCY INJECTION - The repository dependency is injected, not manually created
//EXAMPLE :  private final UserActionLogRepository userActionLogRepository;

//SERVICE


@Service
@RequiredArgsConstructor
public class UserActionLogServiceImpl implements UserActionLogService {

    private final UserActionLogRepository userActionLogRepository;

    @Override
    public void log(User user, UserActionType actionType, String description) {
        UserActionLog log = new UserActionLog();
        log.setUser(user);
        log.setActionType(actionType);
        log.setDescription(description);
        log.setTimestamp(LocalDateTime.now());
        userActionLogRepository.save(log);
    }

    @Override
    public Page<UserActionLog> getAllLogs(Pageable pageable) {
        return userActionLogRepository.findAllByOrderByTimestampDesc(pageable);
    }
}
