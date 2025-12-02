package org.example.photos_app.model;

import jakarta.persistence.*;
import lombok.*;
import org.example.photos_app.model.enums.UserActionType;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_action_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    private UserActionType actionType;

    @Column(length = 1000)
    private String description;

    private String ipAddress;
}
