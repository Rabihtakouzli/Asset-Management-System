package de.uni_bremen.cs.swp.bokerfi.config;

import de.uni_bremen.cs.swp.bokerfi.model.User;
import de.uni_bremen.cs.swp.bokerfi.model.UserRole;
import de.uni_bremen.cs.swp.bokerfi.persistence.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Initialisiert Datenbank-Daten beim Start der Anwendung.
 * Erstellt Standard-Benutzer, falls nicht vorhanden.
 */
@Configuration
public class DataInitializer {
        private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DataInitializer.class);

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Value("${bokerfi.security.default-password:password}")
        private String defaultPassword;

        /**
         * Konstruktor.
         *
         * @param userRepository  Das Benutzer-Repository.
         * @param passwordEncoder Der PasswordEncoder.
         */
        public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
        }

        /**
         * Führt die Initialisierung aus (CommandLineRunner).
         *
         * @return Der Runner.
         */
        @Bean
        public CommandLineRunner initData() {
                return args -> {
                        // Re-enabled admin for bootstrap - tests need initial admin to create users
                        createuserIfNotFound("admin@test.de", "Admin", "User", "1", UserRole.ADMIN);
                        createuserIfNotFound("manager@test.de", "Manager", "User", "2",
                                        UserRole.MANAGER);
                        createuserIfNotFound("employee@test.de", "Employee", "User", "3",
                                        UserRole.EMPLOYEE);
                };
        }

        private void createuserIfNotFound(String email, String firstName, String lastName, String personnelNumber,
                        UserRole role) {
                java.util.Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);

                if (userOpt.isEmpty()) {
                        User user = new User();
                        user.setEmail(email);
                        user.setFirstName(firstName);
                        user.setLastName(lastName);
                        user.setPersonnelNumber(personnelNumber);
                        user.setPassword(passwordEncoder.encode(defaultPassword));
                        user.setRole(role);
                        userRepository.save(user);
                        log.info("Created default user: {}", email);
                } else {
                        // Ensure password is up to date (fix for old plain text passwords in DB)
                        User user = userOpt.get();
                        user.setPassword(passwordEncoder.encode(defaultPassword));
                        userRepository.save(user);
                        log.info("Updated password for default user: {}", email);
                }
        }
}
