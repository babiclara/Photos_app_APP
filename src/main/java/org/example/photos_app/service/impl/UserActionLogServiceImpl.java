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

@Service
@RequiredArgsConstructor
public class UserActionLogServiceImpl implements UserActionLogService {

    private final UserActionLogRepository userActionLogRepository;

    @Override
    public void log(User user, UserActionType actionType, String description, String ipAddress) {
        UserActionLog log = new UserActionLog();
        log.setUser(user);
        log.setActionType(actionType);
        log.setDescription(description);
        log.setIpAddress(ipAddress);
        log.setTimestamp(LocalDateTime.now());

        userActionLogRepository.save(log);
    }

    @Override
    public Page<UserActionLog> getAllLogs(Pageable pageable) {
        return userActionLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    @Override
    public Page<UserActionLog> getLogsForUser(User user, Pageable pageable) {
        return userActionLogRepository.findByUserOrderByTimestampDesc(user, pageable);
    }
}
