package de.uni_bremen.cs.swp.bokerfi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Allgemeine Konfiguration für die Anwendung.
 * Stellt globale Beans zur Verfügung.
 */
@Configuration
public class AppConfig {

    /**
     * Stellt den PasswordEncoder bereit (BCrypt).
     *
     * @return Der PasswordEncoder.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
