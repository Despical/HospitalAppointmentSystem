package com.ce302.hospital.dto;

import java.time.LocalDate;
import java.util.List;

public record DayAvailabilityView(LocalDate date, boolean full, List<TimeSlotView> slots) {
}