package com.ce302.hospital.service;

import com.ce302.hospital.domain.Hospital;
import com.ce302.hospital.dto.HospitalForm;
import com.ce302.hospital.repository.HospitalRepository;
import com.ce302.hospital.support.BusinessException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HospitalService {

	private final HospitalRepository hospitalRepository;

	public List<Hospital> getAllHospitals() {
		return hospitalRepository.findAllByOrderByNameAsc();
	}

	public Hospital getHospital(Long id) {
		return hospitalRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Hospital could not be found."));
	}

	@Transactional
	public Hospital saveHospital(HospitalForm form) {
		Hospital hospital = form.getId() == null ? new Hospital() : getHospital(form.getId());
		hospital.setName(form.getName().trim());
		hospital.setCity(form.getCity().trim());
		hospital.setAddress(form.getAddress().trim());
		hospital.setPhoneNumber(form.getPhoneNumber().trim());
		hospital.setEmail(form.getEmail().trim().toLowerCase());
		return hospitalRepository.save(hospital);
	}

	public HospitalForm toForm(Hospital hospital) {
		HospitalForm form = new HospitalForm();
		form.setId(hospital.getId());
		form.setName(hospital.getName());
		form.setCity(hospital.getCity());
		form.setAddress(hospital.getAddress());
		form.setPhoneNumber(hospital.getPhoneNumber());
		form.setEmail(hospital.getEmail());
		return form;
	}

	public long countHospitals() {
		return hospitalRepository.count();
	}
}