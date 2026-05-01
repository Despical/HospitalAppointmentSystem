package com.ce302.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class DoctorForm {

	private Long id;

	@NotBlank(message = "Doctor name is required.")
	@Size(max = 120, message = "Doctor name must be shorter than 120 characters.")
	private String fullName;

	@NotBlank(message = "National ID is required.")
	@Size(max = 20, message = "National ID must be shorter than 20 characters.")
	private String nationalId;

	@NotBlank(message = "Email address is required.")
	@Email(message = "Enter a valid email address.")
	private String email;

	@NotBlank(message = "Phone number is required.")
	@Size(max = 30, message = "Phone number must be shorter than 30 characters.")
	private String phoneNumber;

	@Size(min = 8, message = "Password must contain at least 8 characters when provided.")
	private String password;

	@NotNull(message = "Select a hospital.")
	private Long hospitalId;

	@NotNull(message = "Select a department.")
	private Long departmentId;

	@NotBlank(message = "Specialty is required.")
	@Size(max = 100, message = "Specialty must be shorter than 100 characters.")
	private String specialty;

	@NotBlank(message = "License number is required.")
	@Size(max = 50, message = "License number must be shorter than 50 characters.")
	private String licenseNumber;

	@NotNull(message = "Daily capacity is required.")
	@Positive(message = "Daily capacity must be a positive number.")
	private Integer dailyCapacity;

	@NotNull(message = "Appointment duration is required.")
	@Positive(message = "Appointment duration must be a positive number.")
	private Integer appointmentDurationMinutes;

	@Size(max = 1000, message = "Biography must be shorter than 1000 characters.")
	private String biography;

	private boolean mondayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime mondayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime mondayEnd;

	private boolean tuesdayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime tuesdayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime tuesdayEnd;

	private boolean wednesdayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime wednesdayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime wednesdayEnd;

	private boolean thursdayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime thursdayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime thursdayEnd;

	private boolean fridayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime fridayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime fridayEnd;

	private boolean saturdayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime saturdayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime saturdayEnd;

	private boolean sundayEnabled;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime sundayStart;
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime sundayEnd;
}