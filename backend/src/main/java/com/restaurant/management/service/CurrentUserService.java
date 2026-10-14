package com.restaurant.management.service;

import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserService {

	private final UserAccountRepository users;

	public CurrentUserService(UserAccountRepository users) {
		this.users = users;
	}

	public UserAccount require() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication.getName() == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in required");
		}
		return users.findByEmailIgnoreCase(authentication.getName())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in required"));
	}
}
