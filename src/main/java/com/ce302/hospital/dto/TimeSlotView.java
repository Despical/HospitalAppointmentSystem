package com.ce302.hospital.dto;

import java.time.LocalTime;

public record TimeSlotView(String label, LocalTime time, boolean available) {
}