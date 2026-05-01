package com.ce302.hospital.service;

import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.DoctorProfile;
import com.ce302.hospital.domain.WorkingSchedule;
import com.ce302.hospital.domain.enums.AppointmentStatus;
import com.ce302.hospital.dto.DayAvailabilityView;
import com.ce302.hospital.dto.TimeSlotView;
import com.ce302.hospital.repository.AppointmentRepository;
import com.ce302.hospital.repository.WorkingScheduleRepository;
import com.ce302.hospital.support.BusinessException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScheduleService {

	private final WorkingScheduleRepository workingScheduleRepository;
	private final AppointmentRepository appointmentRepository;
	private final DoctorService doctorService;

	public DayAvailabilityView getAvailability(Long doctorId, LocalDate date, Long excludeAppointmentId) {
		DoctorProfile doctor = doctorService.getDoctor(doctorId);
		WorkingSchedule schedule = workingScheduleRepository.findByDoctorIdAndDayOfWeekAndActiveTrue(doctorId, date.getDayOfWeek())
				.orElse(null);
		if (schedule == null) {
			return new DayAvailabilityView(date, false, List.of());
		}

		long bookedCount = appointmentRepository.countByDoctorIdAndAppointmentDateAndStatus(doctorId, date, AppointmentStatus.BOOKED);
		Appointment excludedAppointment = excludeAppointmentId == null ? null : appointmentRepository.findById(excludeAppointmentId).orElse(null);
		if (excludedAppointment != null
				&& excludedAppointment.getStatus() == AppointmentStatus.BOOKED
				&& excludedAppointment.getDoctor().getId().equals(doctorId)
				&& excludedAppointment.getAppointmentDate().equals(date)) {
			bookedCount--;
		}

		boolean full = bookedCount >= doctor.getDailyCapacity();
		List<TimeSlotView> slots = new ArrayList<>();
		LocalTime slot = schedule.getStartTime();
		while (slot.isBefore(schedule.getEndTime())) {
			boolean inPast = LocalDateTime.of(date, slot).isBefore(LocalDateTime.now());
			boolean available = !full && !inPast && !appointmentRepository.hasConflict(doctorId, date, slot, excludeAppointmentId);
			slots.add(new TimeSlotView(slot.toString(), slot, available));
			slot = slot.plusMinutes(doctor.getAppointmentDurationMinutes());
		}

		return new DayAvailabilityView(date, full, slots);
	}

	public void assertSlotAvailable(DoctorProfile doctor, LocalDate appointmentDate, LocalTime appointmentTime, Long excludeAppointmentId) {
		if (LocalDateTime.of(appointmentDate, appointmentTime).isBefore(LocalDateTime.now())) {
			throw new BusinessException("Appointments can only be booked for future time slots.");
		}

		WorkingSchedule schedule = workingScheduleRepository.findByDoctorIdAndDayOfWeekAndActiveTrue(doctor.getId(), appointmentDate.getDayOfWeek())
				.orElseThrow(() -> new BusinessException("The doctor is not working on the selected day."));

		if (appointmentTime.isBefore(schedule.getStartTime()) || !appointmentTime.isBefore(schedule.getEndTime())) {
			throw new BusinessException("The selected time is outside the doctor's working hours.");
		}

		long minutesFromStart = Duration.between(schedule.getStartTime(), appointmentTime).toMinutes();
		if (minutesFromStart % doctor.getAppointmentDurationMinutes() != 0) {
			throw new BusinessException("The selected time does not match the doctor's slot interval.");
		}

		long bookedCount = appointmentRepository.countByDoctorIdAndAppointmentDateAndStatus(doctor.getId(), appointmentDate, AppointmentStatus.BOOKED);
		Appointment excludedAppointment = excludeAppointmentId == null ? null : appointmentRepository.findById(excludeAppointmentId).orElse(null);
		if (excludedAppointment != null
				&& excludedAppointment.getStatus() == AppointmentStatus.BOOKED
				&& excludedAppointment.getDoctor().getId().equals(doctor.getId())
				&& excludedAppointment.getAppointmentDate().equals(appointmentDate)) {
			bookedCount--;
		}

		if (bookedCount >= doctor.getDailyCapacity()) {
			throw new BusinessException("The doctor's daily capacity is full for the selected date.");
		}

		if (appointmentRepository.hasConflict(doctor.getId(), appointmentDate, appointmentTime, excludeAppointmentId)) {
			throw new BusinessException("The selected time slot is already booked.");
		}
	}

	public List<WorkingSchedule> getWorkingSchedules(Long doctorId) {
		return workingScheduleRepository.findByDoctorIdOrderByDayOfWeekAsc(doctorId);
	}
}