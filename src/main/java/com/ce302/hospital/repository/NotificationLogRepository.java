package com.ce302.hospital.repository;

import com.ce302.hospital.domain.NotificationLog;
import com.ce302.hospital.domain.enums.NotificationType;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

	boolean existsByAppointmentIdAndTypeAndSentAtAfter(Long appointmentId, NotificationType type, LocalDateTime sentAt);
}