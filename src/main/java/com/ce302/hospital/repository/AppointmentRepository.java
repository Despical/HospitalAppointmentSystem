package com.ce302.hospital.repository;

import com.ce302.hospital.domain.Appointment;
import com.ce302.hospital.domain.enums.AppointmentStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	@Query("""
		select a from Appointment a
		where a.patient.id = :patientId
		and (a.appointmentDate > :today or (a.appointmentDate = :today and a.appointmentTime >= :nowTime))
		order by a.appointmentDate asc, a.appointmentTime asc
		""")
	List<Appointment> findUpcomingForPatient(@Param("patientId") Long patientId,
			@Param("today") LocalDate today,
			@Param("nowTime") LocalTime nowTime);

	@Query("""
		select a from Appointment a
		where a.patient.id = :patientId
		and (a.appointmentDate < :today or (a.appointmentDate = :today and a.appointmentTime < :nowTime))
		order by a.appointmentDate desc, a.appointmentTime desc
		""")
	List<Appointment> findPastForPatient(@Param("patientId") Long patientId,
			@Param("today") LocalDate today,
			@Param("nowTime") LocalTime nowTime);

	@Query("""
		select count(a) > 0 from Appointment a
		where a.doctor.id = :doctorId
		and a.appointmentDate = :appointmentDate
		and a.appointmentTime = :appointmentTime
		and a.status = com.ce302.hospital.domain.enums.AppointmentStatus.BOOKED
		and (:excludeId is null or a.id <> :excludeId)
		""")
	boolean hasConflict(@Param("doctorId") Long doctorId,
			@Param("appointmentDate") LocalDate appointmentDate,
			@Param("appointmentTime") LocalTime appointmentTime,
			@Param("excludeId") Long excludeId);

	long countByDoctorIdAndAppointmentDateAndStatus(Long doctorId, LocalDate appointmentDate, AppointmentStatus status);

	@Query("""
		select a from Appointment a
		where a.doctor.account.id = :doctorAccountId
		and a.appointmentDate = :appointmentDate
		order by a.appointmentTime asc
		""")
	List<Appointment> findDoctorAppointmentsForDay(@Param("doctorAccountId") Long doctorAccountId,
			@Param("appointmentDate") LocalDate appointmentDate);

	@Query("""
		select a from Appointment a
		where a.status = com.ce302.hospital.domain.enums.AppointmentStatus.BOOKED
		and a.appointmentDate between :startDate and :endDate
		order by a.appointmentDate asc, a.appointmentTime asc
		""")
	List<Appointment> findBookedBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
		update Appointment a
		set a.status = com.ce302.hospital.domain.enums.AppointmentStatus.COMPLETED
		where a.status = com.ce302.hospital.domain.enums.AppointmentStatus.BOOKED
		and (a.appointmentDate < :today or (a.appointmentDate = :today and a.appointmentTime < :nowTime))
		""")
	int markPastAppointmentsCompleted(@Param("today") LocalDate today, @Param("nowTime") LocalTime nowTime);

	long countByStatus(AppointmentStatus status);

	long countByHospitalId(Long hospitalId);

	List<Appointment> findTop10ByOrderByCreatedAtDesc();
}