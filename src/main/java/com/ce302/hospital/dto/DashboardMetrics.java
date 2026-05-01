package com.ce302.hospital.dto;

public record DashboardMetrics(long totalAppointments,
		long completedAppointments,
		long cancelledAppointments,
		long totalPatients,
		long totalDoctors) {
}