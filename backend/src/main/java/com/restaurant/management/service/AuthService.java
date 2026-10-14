package com.restaurant.management.service;

import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.UserAccountRepository;
import com.restaurant.management.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private final UserAccountRepository users;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthService(UserAccountRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	public LoginResult login(String email, String password) {
		UserAccount user = users.findByEmailIgnoreCase(email.trim())
			.filter(UserAccount::isActive)
			.orElse(null);
		if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is wrong");
		}
		return new LoginResult(jwtService.issue(user), user.getName(), user.getRole().name(), user.getEmail());
	}

	public record LoginResult(String token, String name, String role, String email) {
	}
}
