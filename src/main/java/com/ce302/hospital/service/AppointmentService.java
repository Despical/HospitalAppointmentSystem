package com.ce302.hospital.service;

import com.ce302.hospital.domain.AppUser;
import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.DoctorProfile;
import com.ce302.hospital.domain.enums.AppointmentStatus;
import com.ce302.hospital.dto.AppointmentBookingForm;
import com.ce302.hospital.dto.AppointmentRescheduleForm;
import com.ce302.hospital.dto.DashboardMetrics;
import com.ce302.hospital.dto.DoctorWorkloadView;
import com.ce302.hospital.repository.AppUserRepository;
import com.ce302.hospital.repository.AppointmentRepository;
import com.ce302.hospital.support.BusinessException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentService {

	private final AppointmentRepository appointmentRepository;
	private final AppUserRepository appUserRepository;
	private final DoctorService doctorService;
	private final ScheduleService scheduleService;
	private final NotificationService notificationService;

	@Transactional
	public Appointment bookAppointment(Long patientId, AppointmentBookingForm form) {
		AppUser patient = appUserRepository.findById(patientId)
				.orElseThrow(() -> new BusinessException("Patient account could not be found."));
		DoctorProfile doctor = doctorService.getDoctor(form.getDoctorId());
		scheduleService.assertSlotAvailable(doctor, form.getAppointmentDate(), form.getAppointmentTime(), null);

		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setDoctor(doctor);
		appointment.setHospital(doctor.getHospital());
		appointment.setDepartment(doctor.getDepartment());
		appointment.setAppointmentDate(form.getAppointmentDate());
		appointment.setAppointmentTime(form.getAppointmentTime());
		appointment.setStatus(AppointmentStatus.BOOKED);
		appointment.setNotes(form.getNotes() == null ? null : form.getNotes().trim());

		Appointment savedAppointment = appointmentRepository.save(appointment);
		notificationService.sendConfirmation(savedAppointment);
		return savedAppointment;
	}

	@Transactional
	public Appointment cancelAppointment(Long patientId, Long appointmentId, String reason) {
		Appointment appointment = getPatientAppointment(patientId, appointmentId);
		if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
			throw new BusinessException("This appointment is already cancelled.");
		}
		appointment.setStatus(AppointmentStatus.CANCELLED);
		appointment.setCancellationReason(reason == null || reason.isBlank() ? "Cancelled by patient" : reason.trim());
		Appointment savedAppointment = appointmentRepository.save(appointment);
		notificationService.sendCancellation(savedAppointment);
		return savedAppointment;
	}

	@Transactional
	public Appointment rescheduleAppointment(Long patientId, Long appointmentId, AppointmentRescheduleForm form) {
		Appointment appointment = getPatientAppointment(patientId, appointmentId);
		if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
			throw new BusinessException("Cancelled appointments cannot be rescheduled.");
		}
		scheduleService.assertSlotAvailable(appointment.getDoctor(), form.getAppointmentDate(), form.getAppointmentTime(), appointment.getId());
		appointment.setAppointmentDate(form.getAppointmentDate());
		appointment.setAppointmentTime(form.getAppointmentTime());
		appointment.setStatus(AppointmentStatus.BOOKED);
		Appointment savedAppointment = appointmentRepository.save(appointment);
		notificationService.sendReschedule(savedAppointment);
		return savedAppointment;
	}

	public Appointment getPatientAppointment(Long patientId, Long appointmentId) {
		Appointment appointment = appointmentRepository.findById(appointmentId)
				.orElseThrow(() -> new BusinessException("Appointment could not be found."));
		if (!appointment.getPatient().getId().equals(patientId)) {
			throw new BusinessException("You do not have access to this appointment.");
		}
		return appointment;
	}

	public List<Appointment> getUpcomingAppointmentsForPatient(Long patientId) {
		refreshPastAppointments();
		return appointmentRepository.findUpcomingForPatient(patientId, LocalDate.now(), LocalTime.now());
	}

	public List<Appointment> getPastAppointmentsForPatient(Long patientId) {
		refreshPastAppointments();
		return appointmentRepository.findPastForPatient(patientId, LocalDate.now(), LocalTime.now());
	}

	public List<Appointment> getDoctorAppointmentsForToday(Long doctorAccountId) {
		refreshPastAppointments();
		return appointmentRepository.findDoctorAppointmentsForDay(doctorAccountId, LocalDate.now());
	}

	public DashboardMetrics getDashboardMetrics() {
		return new DashboardMetrics(
				appointmentRepository.count(),
				appointmentRepository.countByStatus(AppointmentStatus.COMPLETED),
				appointmentRepository.countByStatus(AppointmentStatus.CANCELLED),
				appUserRepository.countByRole(com.ce302.hospital.domain.enums.Role.PATIENT),
				doctorService.countDoctors());
	}

	public List<DoctorWorkloadView> getDoctorWorkloads() {
		LocalDate today = LocalDate.now();
		return doctorService.searchDoctors(null, null).stream()
				.map(doctor -> {
					long booked = appointmentRepository.countByDoctorIdAndAppointmentDateAndStatus(doctor.getId(), today, AppointmentStatus.BOOKED);
					double utilization = doctor.getDailyCapacity() == 0 ? 0.0 : (booked * 100.0) / doctor.getDailyCapacity();
					return new DoctorWorkloadView(
							doctor.getAccount().getFullName(),
							doctor.getSpecialty(),
							doctor.getDepartment().getName(),
							booked,
							doctor.getDailyCapacity(),
							utilization);
				})
				.sorted(Comparator.comparingDouble(DoctorWorkloadView::utilizationPercentage).reversed())
				.toList();
	}

	public List<Appointment> getRecentAppointments() {
		return appointmentRepository.findTop10ByOrderByCreatedAtDesc();
	}

	@Scheduled(cron = "0 */30 * * * *")
	@Transactional
	public void refreshPastAppointments() {
		appointmentRepository.markPastAppointmentsCompleted(LocalDate.now(), LocalTime.now());
	}
}