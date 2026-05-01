package com.ce302.hospital.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "hospitals")
public class Hospital {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(nullable = false, length = 80)
	private String city;

	@Column(nullable = false, length = 255)
	private String address;

	@Column(name = "phone_number", nullable = false, length = 30)
	private String phoneNumber;

	@Column(nullable = false, length = 150)
	private String email;

	@OneToMany(mappedBy = "hospital")
	private List<Department> departments = new ArrayList<>();

	@OneToMany(mappedBy = "hospital")
	private List<DoctorProfile> doctors = new ArrayList<>();
}