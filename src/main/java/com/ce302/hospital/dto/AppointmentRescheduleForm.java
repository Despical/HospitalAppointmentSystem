package com.ce302.hospital.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class AppointmentRescheduleForm {

	@NotNull(message = "Select a new appointment date.")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate appointmentDate;

	@NotNull(message = "Select a new appointment time.")
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime appointmentTime;
}