package com.ce302.hospital.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "doctors", uniqueConstraints = {
	@UniqueConstraint(name = "uk_doctors_license_number", columnNames = "license_number")
})
public class DoctorProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.EAGER, optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "account_id", nullable = false, unique = true)
	private AppUser account;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "hospital_id", nullable = false)
	private Hospital hospital;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "department_id", nullable = false)
	private Department department;

	@Column(nullable = false, length = 100)
	private String specialty;

	@Column(name = "license_number", nullable = false, length = 50)
	private String licenseNumber;

	@Column(name = "daily_capacity", nullable = false)
	private Integer dailyCapacity;

	@Column(name = "appointment_duration_minutes", nullable = false)
	private Integer appointmentDurationMinutes = 15;

	@Column(length = 1000)
	private String biography;

	@OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<WorkingSchedule> schedules = new ArrayList<>();

	public void replaceSchedules(List<WorkingSchedule> newSchedules) {
		schedules.clear();
		for (WorkingSchedule schedule : newSchedules) {
			schedule.setDoctor(this);
			schedules.add(schedule);
		}
	}
}