package com.ce302.hospital.repository;

import com.ce302.hospital.domain.DoctorProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

	@Query("""
		select distinct d from DoctorProfile d
		left join fetch d.schedules
		where d.id = :id
		""")
	Optional<DoctorProfile> findDetailedById(@Param("id") Long id);

	@Query("""
		select d from DoctorProfile d
		where (:hospitalId is null or d.hospital.id = :hospitalId)
		and (:departmentId is null or d.department.id = :departmentId)
		order by d.account.fullName asc
		""")
	List<DoctorProfile> search(@Param("hospitalId") Long hospitalId, @Param("departmentId") Long departmentId);

	Optional<DoctorProfile> findByAccountId(Long accountId);

	Optional<DoctorProfile> findByLicenseNumber(String licenseNumber);
}