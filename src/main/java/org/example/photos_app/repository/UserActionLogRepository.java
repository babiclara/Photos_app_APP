package org.example.photos_app.repository;

import org.example.photos_app.model.User;
import org.example.photos_app.model.UserActionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//REPOSITORY PATTERN

@Repository
public interface UserActionLogRepository extends JpaRepository<UserActionLog, Long> {

//    Page<UserActionLog> findByUserOrderByTimestampDesc(User user, Pageable pageable);

    Page<UserActionLog> findAllByOrderByTimestampDesc(Pageable pageable);
}
