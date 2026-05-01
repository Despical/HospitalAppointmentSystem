package com.ce302.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentForm {

	private Long id;

	@NotNull(message = "Select a hospital.")
	private Long hospitalId;

	@NotBlank(message = "Department name is required.")
	@Size(max = 100, message = "Department name must be shorter than 100 characters.")
	private String name;

	@Size(max = 255, message = "Description must be shorter than 255 characters.")
	private String description;
}