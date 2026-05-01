package com.ce302.hospital.service;

import com.ce302.hospital.domain.Department;
import com.ce302.hospital.dto.DepartmentForm;
import com.ce302.hospital.repository.DepartmentRepository;
import com.ce302.hospital.support.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentService {

	private final DepartmentRepository departmentRepository;
	private final HospitalService hospitalService;

	public List<Department> getAllDepartments() {
		return departmentRepository.findAllByOrderByNameAsc();
	}

	public List<Department> getDepartmentsForHospital(Long hospitalId) {
		if (hospitalId == null) {
			return getAllDepartments();
		}
		return departmentRepository.findByHospitalIdOrderByNameAsc(hospitalId);
	}

	public Department getDepartment(Long id) {
		return departmentRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Department could not be found."));
	}

	@Transactional
	public Department saveDepartment(DepartmentForm form) {
		Department department = form.getId() == null ? new Department() : getDepartment(form.getId());
		department.setHospital(hospitalService.getHospital(form.getHospitalId()));
		department.setName(form.getName().trim());
		department.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
		return departmentRepository.save(department);
	}

	public DepartmentForm toForm(Department department) {
		DepartmentForm form = new DepartmentForm();
		form.setId(department.getId());
		form.setHospitalId(department.getHospital().getId());
		form.setName(department.getName());
		form.setDescription(department.getDescription());
		return form;
	}

	public long countDepartments() {
		return departmentRepository.count();
	}
}