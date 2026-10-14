package com.restaurant.management.config;

import com.restaurant.management.domain.Role;
import com.restaurant.management.domain.UserAccount;
import com.restaurant.management.repository.UserAccountRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class LocalUserSeeder implements ApplicationRunner {

	private final UserAccountRepository users;
	private final PasswordEncoder passwordEncoder;

	public LocalUserSeeder(UserAccountRepository users, PasswordEncoder passwordEncoder) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (users.count() > 0) {
			return;
		}
		users.save(new UserAccount("Admin", "admin@localhost", passwordEncoder.encode("admin"), Role.ADMIN));
		users.save(new UserAccount("Manager", "manager@localhost", passwordEncoder.encode("manager"), Role.MANAGER));
	}
}
