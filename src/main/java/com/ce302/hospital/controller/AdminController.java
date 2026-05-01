package com.ce302.hospital.controller;

import com.ce302.hospital.dto.DepartmentForm;
import com.ce302.hospital.dto.DoctorForm;
import com.ce302.hospital.dto.HospitalForm;
import com.ce302.hospital.service.AppointmentService;
import com.ce302.hospital.service.DepartmentService;
import com.ce302.hospital.service.DoctorService;
import com.ce302.hospital.service.HospitalService;
import com.ce302.hospital.support.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

	private final HospitalService hospitalService;
	private final DepartmentService departmentService;
	private final DoctorService doctorService;
	private final AppointmentService appointmentService;

	@GetMapping("/dashboard")
	public String dashboard(Model model) {
		model.addAttribute("pageTitle", "Administration dashboard");
		model.addAttribute("metrics", appointmentService.getDashboardMetrics());
		model.addAttribute("workloads", appointmentService.getDoctorWorkloads());
		model.addAttribute("recentAppointments", appointmentService.getRecentAppointments());
		return "admin/dashboard";
	}

	@GetMapping("/hospitals")
	public String hospitals(@RequestParam(required = false) Long editId, Model model) {
		model.addAttribute("pageTitle", "Manage hospitals");
		model.addAttribute("hospitals", hospitalService.getAllHospitals());
		model.addAttribute("hospitalForm", editId == null ? new HospitalForm() : hospitalService.toForm(hospitalService.getHospital(editId)));
		return "admin/hospitals";
	}

	@PostMapping("/hospitals")
	public String saveHospital(@Valid @ModelAttribute("hospitalForm") HospitalForm hospitalForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Manage hospitals");
			model.addAttribute("hospitals", hospitalService.getAllHospitals());
			return "admin/hospitals";
		}

		hospitalService.saveHospital(hospitalForm);
		redirectAttributes.addFlashAttribute("successMessage", "Hospital saved successfully.");
		return "redirect:/admin/hospitals";
	}

	@GetMapping("/departments")
	public String departments(@RequestParam(required = false) Long editId, Model model) {
		model.addAttribute("pageTitle", "Manage departments");
		model.addAttribute("departments", departmentService.getAllDepartments());
		model.addAttribute("hospitals", hospitalService.getAllHospitals());
		model.addAttribute("departmentForm", editId == null ? new DepartmentForm() : departmentService.toForm(departmentService.getDepartment(editId)));
		return "admin/departments";
	}

	@PostMapping("/departments")
	public String saveDepartment(@Valid @ModelAttribute("departmentForm") DepartmentForm departmentForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Manage departments");
			model.addAttribute("departments", departmentService.getAllDepartments());
			model.addAttribute("hospitals", hospitalService.getAllHospitals());
			return "admin/departments";
		}

		try {
			departmentService.saveDepartment(departmentForm);
			redirectAttributes.addFlashAttribute("successMessage", "Department saved successfully.");
			return "redirect:/admin/departments";
		} catch (BusinessException exception) {
			model.addAttribute("pageTitle", "Manage departments");
			model.addAttribute("departments", departmentService.getAllDepartments());
			model.addAttribute("hospitals", hospitalService.getAllHospitals());
			model.addAttribute("errorMessage", exception.getMessage());
			return "admin/departments";
		}
	}

	@GetMapping("/doctors")
	public String doctors(@RequestParam(required = false) Long editId, Model model) {
		model.addAttribute("pageTitle", "Manage doctors");
		populateDoctorAdminModel(model, editId == null ? new DoctorForm() : doctorService.getDoctorForm(editId));
		return "admin/doctors";
	}

	@PostMapping("/doctors")
	public String saveDoctor(@Valid @ModelAttribute("doctorForm") DoctorForm doctorForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Manage doctors");
			populateDoctorAdminModel(model, doctorForm);
			return "admin/doctors";
		}

		try {
			doctorService.saveDoctor(doctorForm);
			redirectAttributes.addFlashAttribute("successMessage", "Doctor profile saved successfully.");
			return "redirect:/admin/doctors";
		} catch (BusinessException exception) {
			model.addAttribute("pageTitle", "Manage doctors");
			model.addAttribute("errorMessage", exception.getMessage());
			populateDoctorAdminModel(model, doctorForm);
			return "admin/doctors";
		}
	}

	@PostMapping("/doctors/{doctorId}/delete")
	public String deleteDoctor(@PathVariable Long doctorId, RedirectAttributes redirectAttributes) {
		doctorService.deleteDoctor(doctorId);
		redirectAttributes.addFlashAttribute("successMessage", "Doctor removed successfully.");
		return "redirect:/admin/doctors";
	}

	private void populateDoctorAdminModel(Model model, DoctorForm doctorForm) {
		model.addAttribute("doctorForm", doctorForm);
		model.addAttribute("doctors", doctorService.searchDoctors(null, null));
		model.addAttribute("hospitals", hospitalService.getAllHospitals());
		model.addAttribute("departments", departmentService.getDepartmentsForHospital(doctorForm.getHospitalId()));
	}
}