package com.ce302.hospital.service;

import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.NotificationLog;
import com.ce302.hospital.domain.enums.NotificationChannel;
import com.ce302.hospital.domain.enums.NotificationType;
import com.ce302.hospital.repository.AppointmentRepository;
import com.ce302.hospital.repository.NotificationLogRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final JavaMailSender javaMailSender;
	private final NotificationLogRepository notificationLogRepository;
	private final AppointmentRepository appointmentRepository;

	@Value("${spring.mail.host:}")
	private String mailHost;

	@Value("${spring.mail.username:no-reply@careaxis.local}")
	private String mailFrom;

	@Value("${app.notifications.reminder-hours-ahead:24}")
	private long reminderHoursAhead;

	@Transactional
	public void sendConfirmation(Appointment appointment) {
		sendNotification(appointment, NotificationType.CONFIRMATION,
				"Appointment confirmation",
				"Your appointment has been confirmed for " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime() + ".");
	}

	@Transactional
	public void sendCancellation(Appointment appointment) {
		sendNotification(appointment, NotificationType.CANCELLATION,
				"Appointment cancellation",
				"Your appointment scheduled for " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime() + " has been cancelled.");
	}

	@Transactional
	public void sendReschedule(Appointment appointment) {
		sendNotification(appointment, NotificationType.RESCHEDULE,
				"Appointment updated",
				"Your appointment has been moved to " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime() + ".");
	}

	@Scheduled(cron = "0 0 * * * *")
	@Transactional
	public void sendUpcomingReminders() {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime windowEnd = now.plusHours(reminderHoursAhead);
		appointmentRepository.findBookedBetween(now.toLocalDate(), windowEnd.toLocalDate().plusDays(1))
				.stream()
				.filter(appointment -> {
					LocalDateTime appointmentDateTime = LocalDateTime.of(appointment.getAppointmentDate(), appointment.getAppointmentTime());
					return appointmentDateTime.isAfter(now) && !appointmentDateTime.isAfter(windowEnd);
				})
				.filter(appointment -> !notificationLogRepository.existsByAppointmentIdAndTypeAndSentAtAfter(
						appointment.getId(),
						NotificationType.REMINDER,
						now.minusHours(reminderHoursAhead)))
				.forEach(appointment -> sendNotification(appointment, NotificationType.REMINDER,
						"Upcoming appointment reminder",
						"Reminder: you have an appointment on " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime() + "."));
	}

	private void sendNotification(Appointment appointment, NotificationType type, String subject, String message) {
		logEmailNotification(appointment, type, message, attemptEmail(appointment, subject, message));
		logSmsNotification(appointment, type, message);
	}

	private String attemptEmail(Appointment appointment, String subject, String message) {
		if (mailHost == null || mailHost.isBlank()) {
			return "LOGGED_ONLY";
		}

		try {
			SimpleMailMessage mailMessage = new SimpleMailMessage();
			mailMessage.setFrom(mailFrom);
			mailMessage.setTo(appointment.getPatient().getEmail());
			mailMessage.setSubject(subject);
			mailMessage.setText(message);
			javaMailSender.send(mailMessage);
			return "SENT";
		} catch (Exception exception) {
			return "FAILED";
		}
	}

	private void logEmailNotification(Appointment appointment, NotificationType type, String message, String status) {
		NotificationLog log = new NotificationLog();
		log.setAppointment(appointment);
		log.setChannel(NotificationChannel.EMAIL);
		log.setType(type);
		log.setRecipient(appointment.getPatient().getEmail());
		log.setStatus(status);
		log.setMessage(message);
		notificationLogRepository.save(log);
	}

	private void logSmsNotification(Appointment appointment, NotificationType type, String message) {
		NotificationLog log = new NotificationLog();
		log.setAppointment(appointment);
		log.setChannel(NotificationChannel.SMS);
		log.setType(type);
		log.setRecipient(appointment.getPatient().getPhoneNumber());
		log.setStatus("SIMULATED");
		log.setMessage(message);
		notificationLogRepository.save(log);
	}
}