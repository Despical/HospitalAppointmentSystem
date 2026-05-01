package com.ce302.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegistrationForm {

	@NotBlank(message = "Full name is required.")
	@Size(max = 120, message = "Full name must be shorter than 120 characters.")
	private String fullName;

	@NotBlank(message = "National ID is required.")
	@Pattern(regexp = "^[0-9A-Za-z]{6,20}$", message = "National ID must contain 6 to 20 letters or numbers.")
	private String nationalId;

	@NotBlank(message = "Email address is required.")
	@Email(message = "Enter a valid email address.")
	private String email;

	@NotBlank(message = "Phone number is required.")
	@Size(max = 30, message = "Phone number must be shorter than 30 characters.")
	private String phoneNumber;

	@NotBlank(message = "Password is required.")
	@Size(min = 8, message = "Password must contain at least 8 characters.")
	private String password;

	@NotBlank(message = "Please confirm your password.")
	private String confirmPassword;
}