
package com.employee.management.config;

import com.employee.management.model.AppUser;
import com.employee.management.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class AuthUserInitializer {

    @Value("${app.auth.admin.email}")
    private String adminEmail;

    @Value("${app.auth.admin.password}")
    private String adminPassword;

    @Value("${app.auth.employee.email}")
    private String employeeEmail;

    @Value("${app.auth.employee.password}")
    private String employeePassword;

    @Bean
    public CommandLineRunner initializeUsers(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            createUser(repository, passwordEncoder,
                    adminEmail, adminPassword, "ADMIN");

            createUser(repository, passwordEncoder,
                    employeeEmail, employeePassword, "EMPLOYEE");
        };
    }

    private void createUser(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder,
            String email,
            String password,
            String role
    ) {
        if (repository.findByEmail(email).isPresent()) {
            return;
        }

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);

        repository.save(user);
    }
}
