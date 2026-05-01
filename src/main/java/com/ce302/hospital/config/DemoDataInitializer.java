package com.ce302.hospital.config;

import com.ce302.hospital.domain.AppUser;
import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.Department;
import com.ce302.hospital.domain.DoctorProfile;
import com.ce302.hospital.domain.Hospital;
import com.ce302.hospital.domain.WorkingSchedule;
import com.ce302.hospital.domain.enums.AppointmentStatus;
import com.ce302.hospital.domain.enums.Role;
import com.ce302.hospital.repository.AppUserRepository;
import com.ce302.hospital.repository.AppointmentRepository;
import com.ce302.hospital.repository.DepartmentRepository;
import com.ce302.hospital.repository.DoctorProfileRepository;
import com.ce302.hospital.repository.HospitalRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(value = "app.demo.seed-enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements ApplicationRunner {

	private final HospitalRepository hospitalRepository;
	private final DepartmentRepository departmentRepository;
	private final AppUserRepository appUserRepository;
	private final DoctorProfileRepository doctorProfileRepository;
	private final AppointmentRepository appointmentRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (appUserRepository.count() > 0 || hospitalRepository.count() > 0) {
			return;
		}

		Hospital centralHospital = new Hospital();
		centralHospital.setName("CareAxis Central Hospital");
		centralHospital.setCity("Ankara");
		centralHospital.setAddress("12 Health Avenue, Cankaya");
		centralHospital.setPhoneNumber("+90 312 555 1000");
		centralHospital.setEmail("central@careaxis.example");

		Hospital riversideHospital = new Hospital();
		riversideHospital.setName("CareAxis Riverside Clinic");
		riversideHospital.setCity("Istanbul");
		riversideHospital.setAddress("28 Riverside Boulevard, Besiktas");
		riversideHospital.setPhoneNumber("+90 212 555 1001");
		riversideHospital.setEmail("riverside@careaxis.example");

		hospitalRepository.saveAll(List.of(centralHospital, riversideHospital));

		Department cardiology = createDepartment(centralHospital, "Cardiology", "Heart and vascular care.");
		Department dermatology = createDepartment(centralHospital, "Dermatology", "Skin, hair, and nail care.");
		Department pediatrics = createDepartment(riversideHospital, "Pediatrics", "Child health and preventive care.");
		departmentRepository.saveAll(List.of(cardiology, dermatology, pediatrics));

		AppUser admin = createUser("90000000001", "System Administrator", "admin@careaxis.example", "+90 530 000 0001", Role.ADMIN);
		AppUser patient = createUser("90000000002", "Emily Carter", "patient@careaxis.example", "+90 530 000 0002", Role.PATIENT);
		AppUser doctorAccount = createUser("90000000003", "Dr. Daniel Brooks", "doctor@careaxis.example", "+90 530 000 0003", Role.DOCTOR);
		appUserRepository.saveAll(List.of(admin, patient, doctorAccount));

		DoctorProfile doctor = new DoctorProfile();
		doctor.setAccount(doctorAccount);
		doctor.setHospital(centralHospital);
		doctor.setDepartment(cardiology);
		doctor.setSpecialty("Cardiology");
		doctor.setLicenseNumber("CARD-2026-001");
		doctor.setDailyCapacity(20);
		doctor.setAppointmentDurationMinutes(15);
		doctor.setBiography("Consultant cardiologist focused on preventive and long-term heart care.");
		doctor.replaceSchedules(List.of(
				createSchedule(DayOfWeek.MONDAY, "09:00", "13:00"),
				createSchedule(DayOfWeek.TUESDAY, "09:00", "13:00"),
				createSchedule(DayOfWeek.WEDNESDAY, "10:00", "14:00"),
				createSchedule(DayOfWeek.THURSDAY, "09:00", "13:00"),
				createSchedule(DayOfWeek.FRIDAY, "09:00", "12:00")));
		doctorProfileRepository.save(doctor);

		Appointment upcomingAppointment = new Appointment();
		upcomingAppointment.setPatient(patient);
		upcomingAppointment.setDoctor(doctor);
		upcomingAppointment.setHospital(centralHospital);
		upcomingAppointment.setDepartment(cardiology);
		upcomingAppointment.setAppointmentDate(LocalDate.now().plusDays(1));
		upcomingAppointment.setAppointmentTime(LocalTime.of(10, 0));
		upcomingAppointment.setStatus(AppointmentStatus.BOOKED);
		upcomingAppointment.setNotes("Routine follow-up consultation.");

		Appointment completedAppointment = new Appointment();
		completedAppointment.setPatient(patient);
		completedAppointment.setDoctor(doctor);
		completedAppointment.setHospital(centralHospital);
		completedAppointment.setDepartment(cardiology);
		completedAppointment.setAppointmentDate(LocalDate.now().minusDays(3));
		completedAppointment.setAppointmentTime(LocalTime.of(11, 15));
		completedAppointment.setStatus(AppointmentStatus.COMPLETED);
		completedAppointment.setNotes("Previous consultation.");

		appointmentRepository.saveAll(List.of(upcomingAppointment, completedAppointment));
	}

	private Department createDepartment(Hospital hospital, String name, String description) {
		Department department = new Department();
		department.setHospital(hospital);
		department.setName(name);
		department.setDescription(description);
		return department;
	}

	private AppUser createUser(String nationalId, String fullName, String email, String phone, Role role) {
		AppUser user = new AppUser();
		user.setNationalId(nationalId);
		user.setFullName(fullName);
		user.setEmail(email);
		user.setPhoneNumber(phone);
		user.setPassword(passwordEncoder.encode("Password123!"));
		user.setRole(role);
		user.setEnabled(true);
		return user;
	}

	private WorkingSchedule createSchedule(DayOfWeek dayOfWeek, String startTime, String endTime) {
		WorkingSchedule schedule = new WorkingSchedule();
		schedule.setDayOfWeek(dayOfWeek);
		schedule.setStartTime(LocalTime.parse(startTime));
		schedule.setEndTime(LocalTime.parse(endTime));
		schedule.setActive(true);
		return schedule;
	}
}