package com.ce302.hospital.service;

import com.ce302.hospital.domain.AppUser;
import com.ce302.hospital.domain.Department;
import com.ce302.hospital.domain.DoctorProfile;
import com.ce302.hospital.domain.Hospital;
import com.ce302.hospital.domain.WorkingSchedule;
import com.ce302.hospital.domain.enums.Role;
import com.ce302.hospital.dto.DoctorForm;
import com.ce302.hospital.repository.AppUserRepository;
import com.ce302.hospital.repository.DoctorProfileRepository;
import com.ce302.hospital.support.BusinessException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorService {

	private final DoctorProfileRepository doctorProfileRepository;
	private final AppUserRepository appUserRepository;
	private final HospitalService hospitalService;
	private final DepartmentService departmentService;
	private final PasswordEncoder passwordEncoder;

	public List<DoctorProfile> searchDoctors(Long hospitalId, Long departmentId) {
		return doctorProfileRepository.search(hospitalId, departmentId);
	}

	public DoctorProfile getDoctor(Long id) {
		return doctorProfileRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Doctor could not be found."));
	}

	@Transactional(readOnly = true)
	public DoctorForm getDoctorForm(Long id) {
		DoctorProfile doctor = doctorProfileRepository.findDetailedById(id)
				.orElseThrow(() -> new BusinessException("Doctor could not be found."));
		return toForm(doctor);
	}

	public DoctorProfile getDoctorByAccountId(Long accountId) {
		return doctorProfileRepository.findByAccountId(accountId)
				.orElseThrow(() -> new BusinessException("Doctor profile could not be found."));
	}

	@Transactional
	public DoctorProfile saveDoctor(DoctorForm form) {
		DoctorProfile doctor = form.getId() == null ? new DoctorProfile() : getDoctor(form.getId());
		validateUniqueness(form, doctor.getId(), doctor.getAccount() == null ? null : doctor.getAccount().getId());

		Hospital hospital = hospitalService.getHospital(form.getHospitalId());
		Department department = departmentService.getDepartment(form.getDepartmentId());
		if (!department.getHospital().getId().equals(hospital.getId())) {
			throw new BusinessException("The selected department does not belong to the selected hospital.");
		}

		AppUser account = doctor.getAccount();
		if (account == null) {
			account = new AppUser();
		}
		account.setFullName(form.getFullName().trim());
		account.setNationalId(form.getNationalId().trim());
		account.setEmail(form.getEmail().trim().toLowerCase());
		account.setPhoneNumber(form.getPhoneNumber().trim());
		account.setRole(Role.DOCTOR);
		account.setEnabled(true);

		if (doctor.getId() == null) {
			if (form.getPassword() == null || form.getPassword().isBlank()) {
				throw new BusinessException("A password is required for a new doctor account.");
			}
			account.setPassword(passwordEncoder.encode(form.getPassword()));
		} else if (form.getPassword() != null && !form.getPassword().isBlank()) {
			account.setPassword(passwordEncoder.encode(form.getPassword()));
		}

		doctor.setAccount(account);
		doctor.setHospital(hospital);
		doctor.setDepartment(department);
		doctor.setSpecialty(form.getSpecialty().trim());
		doctor.setLicenseNumber(form.getLicenseNumber().trim());
		doctor.setDailyCapacity(form.getDailyCapacity());
		doctor.setAppointmentDurationMinutes(form.getAppointmentDurationMinutes());
		doctor.setBiography(form.getBiography() == null ? null : form.getBiography().trim());
		doctor.replaceSchedules(buildSchedules(form));

		return doctorProfileRepository.save(doctor);
	}

	@Transactional
	public void deleteDoctor(Long doctorId) {
		doctorProfileRepository.delete(getDoctor(doctorId));
	}

	public DoctorForm toForm(DoctorProfile doctor) {
		DoctorForm form = new DoctorForm();
		form.setId(doctor.getId());
		form.setFullName(doctor.getAccount().getFullName());
		form.setNationalId(doctor.getAccount().getNationalId());
		form.setEmail(doctor.getAccount().getEmail());
		form.setPhoneNumber(doctor.getAccount().getPhoneNumber());
		form.setHospitalId(doctor.getHospital().getId());
		form.setDepartmentId(doctor.getDepartment().getId());
		form.setSpecialty(doctor.getSpecialty());
		form.setLicenseNumber(doctor.getLicenseNumber());
		form.setDailyCapacity(doctor.getDailyCapacity());
		form.setAppointmentDurationMinutes(doctor.getAppointmentDurationMinutes());
		form.setBiography(doctor.getBiography());

		doctor.getSchedules().forEach(schedule -> applyScheduleToForm(form, schedule));
		return form;
	}

	public long countDoctors() {
		return doctorProfileRepository.count();
	}

	private void validateUniqueness(DoctorForm form, Long doctorId, Long accountId) {
		appUserRepository.findByNationalId(form.getNationalId().trim())
				.filter(existing -> !existing.getId().equals(accountId))
				.ifPresent(existing -> {
					throw new BusinessException("This national ID is already in use.");
				});

		appUserRepository.findByEmail(form.getEmail().trim().toLowerCase())
				.filter(existing -> !existing.getId().equals(accountId))
				.ifPresent(existing -> {
					throw new BusinessException("This email address is already in use.");
				});

		doctorProfileRepository.findByLicenseNumber(form.getLicenseNumber().trim())
				.filter(existing -> !existing.getId().equals(doctorId))
				.ifPresent(existing -> {
					throw new BusinessException("This license number is already in use.");
				});
	}

	private List<WorkingSchedule> buildSchedules(DoctorForm form) {
		List<WorkingSchedule> schedules = new ArrayList<>();
		addScheduleIfEnabled(schedules, DayOfWeek.MONDAY, form.isMondayEnabled(), form.getMondayStart(), form.getMondayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.TUESDAY, form.isTuesdayEnabled(), form.getTuesdayStart(), form.getTuesdayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.WEDNESDAY, form.isWednesdayEnabled(), form.getWednesdayStart(), form.getWednesdayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.THURSDAY, form.isThursdayEnabled(), form.getThursdayStart(), form.getThursdayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.FRIDAY, form.isFridayEnabled(), form.getFridayStart(), form.getFridayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.SATURDAY, form.isSaturdayEnabled(), form.getSaturdayStart(), form.getSaturdayEnd());
		addScheduleIfEnabled(schedules, DayOfWeek.SUNDAY, form.isSundayEnabled(), form.getSundayStart(), form.getSundayEnd());

		if (schedules.isEmpty()) {
			throw new BusinessException("At least one working day and shift must be configured.");
		}
		return schedules;
	}

	private void addScheduleIfEnabled(List<WorkingSchedule> schedules,
			DayOfWeek dayOfWeek,
			boolean enabled,
			LocalTime startTime,
			LocalTime endTime) {
		if (!enabled) {
			return;
		}
		if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
			throw new BusinessException("Each enabled working day must include a valid start and end time.");
		}
		WorkingSchedule schedule = new WorkingSchedule();
		schedule.setDayOfWeek(dayOfWeek);
		schedule.setStartTime(startTime);
		schedule.setEndTime(endTime);
		schedule.setActive(true);
		schedules.add(schedule);
	}

	private void applyScheduleToForm(DoctorForm form, WorkingSchedule schedule) {
		switch (schedule.getDayOfWeek()) {
			case MONDAY -> {
				form.setMondayEnabled(true);
				form.setMondayStart(schedule.getStartTime());
				form.setMondayEnd(schedule.getEndTime());
			}
			case TUESDAY -> {
				form.setTuesdayEnabled(true);
				form.setTuesdayStart(schedule.getStartTime());
				form.setTuesdayEnd(schedule.getEndTime());
			}
			case WEDNESDAY -> {
				form.setWednesdayEnabled(true);
				form.setWednesdayStart(schedule.getStartTime());
				form.setWednesdayEnd(schedule.getEndTime());
			}
			case THURSDAY -> {
				form.setThursdayEnabled(true);
				form.setThursdayStart(schedule.getStartTime());
				form.setThursdayEnd(schedule.getEndTime());
			}
			case FRIDAY -> {
				form.setFridayEnabled(true);
				form.setFridayStart(schedule.getStartTime());
				form.setFridayEnd(schedule.getEndTime());
			}
			case SATURDAY -> {
				form.setSaturdayEnabled(true);
				form.setSaturdayStart(schedule.getStartTime());
				form.setSaturdayEnd(schedule.getEndTime());
			}
			case SUNDAY -> {
				form.setSundayEnabled(true);
				form.setSundayStart(schedule.getStartTime());
				form.setSundayEnd(schedule.getEndTime());
			}
		}
	}
}