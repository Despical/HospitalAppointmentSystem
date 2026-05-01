package com.ce302.hospital.repository;

import com.ce302.hospital.domain.WorkingSchedule;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkingScheduleRepository extends JpaRepository<WorkingSchedule, Long> {

	List<WorkingSchedule> findByDoctorIdOrderByDayOfWeekAsc(Long doctorId);

	Optional<WorkingSchedule> findByDoctorIdAndDayOfWeekAndActiveTrue(Long doctorId, DayOfWeek dayOfWeek);
}