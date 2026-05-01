package com.ce302.hospital.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class AppointmentBookingForm {

	@NotNull(message = "Select a doctor.")
	private Long doctorId;

	@NotNull(message = "Select an appointment date.")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate appointmentDate;

	@NotNull(message = "Select an appointment time.")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime appointmentTime;

	@Size(max = 500, message = "Notes must be shorter than 500 characters.")
	private String notes;
}