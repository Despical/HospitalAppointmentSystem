package com.ce302.hospital.repository;

import com.ce302.hospital.domain.Department;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

	List<Department> findAllByOrderByNameAsc();

	List<Department> findByHospitalIdOrderByNameAsc(Long hospitalId);
}