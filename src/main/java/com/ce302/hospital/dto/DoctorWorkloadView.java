package com.ce302.hospital.dto;

public record DoctorWorkloadView(String doctorName,
		String specialty,
		String departmentName,
		long bookedAppointments,
		int dailyCapacity,
		double utilizationPercentage) {
}