package org.task.manager;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.task.manager.entity.User;
import org.task.manager.enums.Role;
import org.task.manager.repositories.UserRepository;

@SpringBootApplication
@EnableMethodSecurity
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	@Bean
	public CommandLineRunner initAdmin(UserRepository userRepo, PasswordEncoder encoder) {
		return args -> {
			if (!userRepo.existsByEmail("kanad007@gmail.com")) {
				User admin = new User();
				admin.setEmail("kanad007@gmail.com");
				admin.setUsername("kanad");
				admin.setPassword(encoder.encode("kanad007+"));
				admin.setRole(Role.ROLE_ADMIN); // Your enum
				userRepo.save(admin);
			}
		};
	}

}
