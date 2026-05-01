package com.ce302.hospital.service;

import com.ce302.hospital.domain.AppUser;
import com.ce302.hospital.domain.enums.Role;
import com.ce302.hospital.dto.RegistrationForm;
import com.ce302.hospital.repository.AppUserRepository;
import com.ce302.hospital.support.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

	private final AppUserRepository appUserRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public AppUser registerPatient(RegistrationForm form) {
		if (!form.getPassword().equals(form.getConfirmPassword())) {
			throw new BusinessException("Passwords do not match.");
		}
		if (appUserRepository.existsByNationalId(form.getNationalId())) {
			throw new BusinessException("This national ID is already registered.");
		}
		if (appUserRepository.existsByEmail(form.getEmail())) {
			throw new BusinessException("This email address is already registered.");
		}

		AppUser user = new AppUser();
		user.setFullName(form.getFullName().trim());
		user.setNationalId(form.getNationalId().trim());
		user.setEmail(form.getEmail().trim().toLowerCase());
		user.setPhoneNumber(form.getPhoneNumber().trim());
		user.setPassword(passwordEncoder.encode(form.getPassword()));
		user.setRole(Role.PATIENT);
		user.setEnabled(true);
		return appUserRepository.save(user);
	}

	public long countPatients() {
		return appUserRepository.countByRole(Role.PATIENT);
	}
}