package com.ce302.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HospitalForm {

	private Long id;

	@NotBlank(message = "Hospital name is required.")
	@Size(max = 120, message = "Hospital name must be shorter than 120 characters.")
	private String name;

	@NotBlank(message = "City is required.")
	@Size(max = 80, message = "City must be shorter than 80 characters.")
	private String city;

	@NotBlank(message = "Address is required.")
	@Size(max = 255, message = "Address must be shorter than 255 characters.")
	private String address;

	@NotBlank(message = "Phone number is required.")
	@Size(max = 30, message = "Phone number must be shorter than 30 characters.")
	private String phoneNumber;

	@NotBlank(message = "Email address is required.")
	@Email(message = "Enter a valid email address.")
	private String email;
}