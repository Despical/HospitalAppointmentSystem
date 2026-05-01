package com.ce302.hospital.repository;

import com.ce302.hospital.domain.Hospital;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

	List<Hospital> findAllByOrderByNameAsc();
}