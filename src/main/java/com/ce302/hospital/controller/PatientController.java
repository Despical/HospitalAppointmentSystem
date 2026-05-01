package com.ce302.hospital.controller;

import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.DoctorProfile;
import com.ce302.hospital.dto.AppointmentBookingForm;
import com.ce302.hospital.dto.AppointmentRescheduleForm;
import com.ce302.hospital.dto.DayAvailabilityView;
import com.ce302.hospital.security.CustomUserPrincipal;
import com.ce302.hospital.service.AppointmentService;
import com.ce302.hospital.service.DepartmentService;
import com.ce302.hospital.service.DoctorService;
import com.ce302.hospital.service.HospitalService;
import com.ce302.hospital.service.ScheduleService;
import com.ce302.hospital.support.BusinessException;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

	private final AppointmentService appointmentService;
	private final HospitalService hospitalService;
	private final DepartmentService departmentService;
	private final DoctorService doctorService;
	private final ScheduleService scheduleService;

	@GetMapping("/appointments")
	public String appointments(@AuthenticationPrincipal CustomUserPrincipal principal, Model model) {
		model.addAttribute("pageTitle", "My appointments");
		model.addAttribute("appointments", appointmentService.getUpcomingAppointmentsForPatient(principal.getId()));
		return "patient/appointments";
	}

	@GetMapping("/history")
	public String history(@AuthenticationPrincipal CustomUserPrincipal principal, Model model) {
		model.addAttribute("pageTitle", "Appointment history");
		model.addAttribute("appointments", appointmentService.getPastAppointmentsForPatient(principal.getId()));
		return "patient/history";
	}

	@GetMapping("/book")
	public String book(@RequestParam(required = false) Long hospitalId,
			@RequestParam(required = false) Long departmentId,
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate,
			Model model) {
		AppointmentBookingForm bookingForm = new AppointmentBookingForm();
		bookingForm.setDoctorId(doctorId);
		bookingForm.setAppointmentDate(appointmentDate);
		populateBookingModel(model, bookingForm, hospitalId, departmentId, null);
		model.addAttribute("pageTitle", "Book an appointment");
		return "patient/book";
	}

	@PostMapping("/appointments")
	public String createAppointment(@AuthenticationPrincipal CustomUserPrincipal principal,
			@Valid @ModelAttribute("bookingForm") AppointmentBookingForm bookingForm,
			BindingResult bindingResult,
			@RequestParam(required = false) Long hospitalId,
			@RequestParam(required = false) Long departmentId,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			populateBookingModel(model, bookingForm, hospitalId, departmentId, null);
			model.addAttribute("pageTitle", "Book an appointment");
			return "patient/book";
		}

		try {
			appointmentService.bookAppointment(principal.getId(), bookingForm);
			redirectAttributes.addFlashAttribute("successMessage", "Appointment booked successfully.");
			return "redirect:/patient/appointments";
		} catch (BusinessException exception) {
			model.addAttribute("errorMessage", exception.getMessage());
			populateBookingModel(model, bookingForm, hospitalId, departmentId, null);
			model.addAttribute("pageTitle", "Book an appointment");
			return "patient/book";
		}
	}

	@PostMapping("/appointments/{appointmentId}/cancel")
	public String cancelAppointment(@AuthenticationPrincipal CustomUserPrincipal principal,
			@PathVariable Long appointmentId,
			@RequestParam(required = false) String reason,
			RedirectAttributes redirectAttributes) {
		try {
			appointmentService.cancelAppointment(principal.getId(), appointmentId, reason);
			redirectAttributes.addFlashAttribute("successMessage", "Appointment cancelled successfully.");
		} catch (BusinessException exception) {
			redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
		}
		return "redirect:/patient/appointments";
	}

	@GetMapping("/appointments/{appointmentId}/reschedule")
	public String rescheduleForm(@AuthenticationPrincipal CustomUserPrincipal principal,
			@PathVariable Long appointmentId,
			Model model) {
		Appointment appointment = appointmentService.getPatientAppointment(principal.getId(), appointmentId);
		AppointmentRescheduleForm form = new AppointmentRescheduleForm();
		form.setAppointmentDate(appointment.getAppointmentDate());
		form.setAppointmentTime(appointment.getAppointmentTime());
		model.addAttribute("pageTitle", "Reschedule appointment");
		model.addAttribute("appointment", appointment);
		model.addAttribute("rescheduleForm", form);
		model.addAttribute("availability", scheduleService.getAvailability(
				appointment.getDoctor().getId(),
				appointment.getAppointmentDate(),
				appointment.getId()));
		model.addAttribute("today", LocalDate.now());
		return "patient/reschedule";
	}

	@PostMapping("/appointments/{appointmentId}/reschedule")
	public String rescheduleAppointment(@AuthenticationPrincipal CustomUserPrincipal principal,
			@PathVariable Long appointmentId,
			@Valid @ModelAttribute("rescheduleForm") AppointmentRescheduleForm rescheduleForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		Appointment appointment = appointmentService.getPatientAppointment(principal.getId(), appointmentId);
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Reschedule appointment");
			model.addAttribute("appointment", appointment);
			model.addAttribute("availability", scheduleService.getAvailability(
					appointment.getDoctor().getId(),
					rescheduleForm.getAppointmentDate(),
					appointment.getId()));
			model.addAttribute("today", LocalDate.now());
			return "patient/reschedule";
		}

		try {
			appointmentService.rescheduleAppointment(principal.getId(), appointmentId, rescheduleForm);
			redirectAttributes.addFlashAttribute("successMessage", "Appointment updated successfully.");
			return "redirect:/patient/appointments";
		} catch (BusinessException exception) {
			model.addAttribute("pageTitle", "Reschedule appointment");
			model.addAttribute("appointment", appointment);
			model.addAttribute("availability", scheduleService.getAvailability(
					appointment.getDoctor().getId(),
					rescheduleForm.getAppointmentDate(),
					appointment.getId()));
			model.addAttribute("today", LocalDate.now());
			model.addAttribute("errorMessage", exception.getMessage());
			return "patient/reschedule";
		}
	}

	private void populateBookingModel(Model model,
			AppointmentBookingForm bookingForm,
			Long hospitalId,
			Long departmentId,
			Long excludeAppointmentId) {
		Long selectedHospitalId = hospitalId;
		Long selectedDepartmentId = departmentId;
		DoctorProfile selectedDoctor = null;
		DayAvailabilityView availability = null;

		if (bookingForm.getDoctorId() != null) {
			selectedDoctor = doctorService.getDoctor(bookingForm.getDoctorId());
			selectedHospitalId = selectedDoctor.getHospital().getId();
			selectedDepartmentId = selectedDoctor.getDepartment().getId();
			if (bookingForm.getAppointmentDate() != null) {
				availability = scheduleService.getAvailability(selectedDoctor.getId(), bookingForm.getAppointmentDate(), excludeAppointmentId);
			}
		}

		model.addAttribute("bookingForm", bookingForm);
		model.addAttribute("hospitals", hospitalService.getAllHospitals());
		model.addAttribute("departments", departmentService.getDepartmentsForHospital(selectedHospitalId));
		model.addAttribute("doctors", doctorService.searchDoctors(selectedHospitalId, selectedDepartmentId));
		model.addAttribute("selectedHospitalId", selectedHospitalId);
		model.addAttribute("selectedDepartmentId", selectedDepartmentId);
		model.addAttribute("selectedDoctor", selectedDoctor);
		model.addAttribute("availability", availability);
		model.addAttribute("today", LocalDate.now());
	}
}