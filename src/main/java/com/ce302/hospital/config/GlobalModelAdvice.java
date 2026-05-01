package com.ce302.hospital.config;

import com.ce302.hospital.security.CustomUserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

	@ModelAttribute("authenticated")
	public boolean authenticated(Authentication authentication) {
		return authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal;
	}

	@ModelAttribute("currentUserName")
	public String currentUserName(Authentication authentication) {
		if (authentication != null && authentication.getPrincipal() instanceof CustomUserPrincipal principal) {
			return principal.getFullName();
		}
		return null;
	}

	@ModelAttribute("isPatient")
	public boolean isPatient(Authentication authentication) {
		return hasRole(authentication, "PATIENT");
	}

	@ModelAttribute("isDoctor")
	public boolean isDoctor(Authentication authentication) {
		return hasRole(authentication, "DOCTOR");
	}

	@ModelAttribute("isAdmin")
	public boolean isAdmin(Authentication authentication) {
		return hasRole(authentication, "ADMIN");
	}

	private boolean hasRole(Authentication authentication, String role) {
		return authentication != null
				&& authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
	}
}