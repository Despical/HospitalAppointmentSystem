package com.ce302.hospital.controller;

import com.ce302.hospital.dto.RegistrationForm;
import com.ce302.hospital.security.CustomUserPrincipal;
import com.ce302.hospital.service.DepartmentService;
import com.ce302.hospital.service.DoctorService;
import com.ce302.hospital.service.HospitalService;
import com.ce302.hospital.service.UserService;
import com.ce302.hospital.support.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class HomeController {

	private final HospitalService hospitalService;
	private final DepartmentService departmentService;
	private final DoctorService doctorService;
	private final UserService userService;

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("pageTitle", "Hospital Appointment System");
		model.addAttribute("hospitalCount", hospitalService.countHospitals());
		model.addAttribute("departmentCount", departmentService.countDepartments());
		model.addAttribute("doctorCount", doctorService.countDoctors());
		model.addAttribute("hospitals", hospitalService.getAllHospitals());
		return "index";
	}

	@GetMapping("/login")
	public String login(Authentication authentication, Model model) {
		if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal) {
			return "redirect:/dashboard";
		}
		model.addAttribute("pageTitle", "Sign in");
		return "auth/login";
	}

	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("pageTitle", "Create patient account");
		model.addAttribute("registrationForm", new RegistrationForm());
		return "auth/register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm registrationForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Create patient account");
			return "auth/register";
		}

		try {
			userService.registerPatient(registrationForm);
			redirectAttributes.addFlashAttribute("successMessage", "Your account has been created. You can sign in now.");
			return "redirect:/login";
		} catch (BusinessException exception) {
			model.addAttribute("pageTitle", "Create patient account");
			model.addAttribute("errorMessage", exception.getMessage());
			return "auth/register";
		}
	}

	@GetMapping("/dashboard")
	public String dashboard(Authentication authentication) {
		if (authentication != null && authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"))) {
			return "redirect:/admin/dashboard";
		}
		if (authentication != null && authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_DOCTOR"))) {
			return "redirect:/doctor/dashboard";
		}
		return "redirect:/patient/appointments";
	}
}