package com.ce302.hospital.repository;

import com.ce302.hospital.domain.AppUser;
import com.ce302.hospital.domain.enums.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByNationalId(String nationalId);

	Optional<AppUser> findByEmail(String email);

	boolean existsByNationalId(String nationalId);

	boolean existsByEmail(String email);

	long countByRole(Role role);

	List<AppUser> findAllByRoleOrderByFullNameAsc(Role role);
}