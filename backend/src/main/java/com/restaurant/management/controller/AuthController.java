package com.restaurant.management.controller;

import com.restaurant.management.service.AuthService;
import com.restaurant.management.service.CurrentUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

	private final AuthService auth;
	private final CurrentUserService currentUser;

	public AuthController(AuthService auth, CurrentUserService currentUser) {
		this.auth = auth;
		this.currentUser = currentUser;
	}

	@PostMapping("/auth/login")
	public AuthService.LoginResult login(@Valid @RequestBody LoginRequest request) {
		return auth.login(request.email(), request.password());
	}

	@GetMapping("/me")
	public MeResponse me() {
		var user = currentUser.require();
		return new MeResponse(user.getName(), user.getEmail(), user.getRole().name());
	}

	public record LoginRequest(
		@NotBlank(message = "Email is required") String email,
		@NotBlank(message = "Password is required") String password
	) {
	}

	public record MeResponse(String name, String email, String role) {
	}
}
