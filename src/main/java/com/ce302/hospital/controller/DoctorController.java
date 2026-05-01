package com.ce302.hospital.controller;

import com.ce302.hospital.security.CustomUserPrincipal;
import com.ce302.hospital.service.AppointmentService;
import com.ce302.hospital.service.DoctorService;
import com.ce302.hospital.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

	private final DoctorService doctorService;
	private final AppointmentService appointmentService;
	private final ScheduleService scheduleService;

	@GetMapping("/dashboard")
	public String dashboard(@AuthenticationPrincipal CustomUserPrincipal principal, Model model) {
		var doctor = doctorService.getDoctorByAccountId(principal.getId());
		model.addAttribute("pageTitle", "Doctor dashboard");
		model.addAttribute("doctor", doctor);
		model.addAttribute("appointments", appointmentService.getDoctorAppointmentsForToday(principal.getId()));
		model.addAttribute("schedules", scheduleService.getWorkingSchedules(doctor.getId()));
		return "doctor/dashboard";
	}
}