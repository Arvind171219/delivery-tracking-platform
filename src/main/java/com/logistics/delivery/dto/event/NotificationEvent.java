package com.logistics.delivery.dto.event;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEvent {

    private Long userId;
    private String email;
    private String phone;
    private NotificationType type;
    private String subject;
    private String message;
    private Map<String, Object> data;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public enum NotificationType {
        EMAIL, SMS, PUSH, IN_APP
    }

    public static NotificationEvent email(Long userId, String email, String subject, String message) {
        return NotificationEvent.builder()
                .userId(userId)
                .email(email)
                .type(NotificationType.EMAIL)
                .subject(subject)
                .message(message)
                .build();
    }
}
