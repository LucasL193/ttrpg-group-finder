package gr.aueb.cf.ttrpgfinder.security;

import gr.aueb.cf.ttrpgfinder.model.Role;
import gr.aueb.cf.ttrpgfinder.model.User;
import gr.aueb.cf.ttrpgfinder.repository.RoleRepository;
import gr.aueb.cf.ttrpgfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.password}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRoleName("ADMIN")) {
            return;
        }
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            log.warn("No admin exists and ADMIN_* variables are not set");
            return;
        }
        if (password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD must be 8-72 characters");
        }
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        if (userRepository.existsByUsername(username) || userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException("Admin username or email already belongs to another user");
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role ADMIN not found"));

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setName("Admin");
        admin.setSurname("Admin");
        admin.setRole(adminRole);
        userRepository.save(admin);
        log.info("Admin user created");
    }
}
