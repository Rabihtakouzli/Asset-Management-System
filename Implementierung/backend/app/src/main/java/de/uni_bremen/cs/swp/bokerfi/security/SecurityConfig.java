package de.uni_bremen.cs.swp.bokerfi.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Sicherheitskonfiguration für die Anwendung.
 * Konfiguriert Filter, Berechtigungen und Session-Management.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final TokenAuthenticationFilter tokenAuthenticationFilter;

    public SecurityConfig(TokenAuthenticationFilter tokenAuthenticationFilter) {
        this.tokenAuthenticationFilter = tokenAuthenticationFilter;
    }

    /**
     * Konfiguriert die Security-Filterkette.
     * Deaktiviert CSRF, erlaubt alle Anfragen (Authorisierung via Annotationen)
     * und fügt den Token-Filter hinzu.
     *
     * @param http Das HttpSecurity Objekt.
     * @return Die konfigurierte Filterkette.
     * @throws Exception Bei Konfigurationsfehlern.
     */
    /**
     * Konfiguriert die Security-Filterkette.
     * Deaktiviert CSRF, erlaubt alle Anfragen (Authorisierung via Annotationen)
     * und fügt den Token-Filter hinzu.
     *
     * @param http Das HttpSecurity Objekt.
     * @return Die konfigurierte Filterkette.
     * @throws Exception Bei Konfigurationsfehlern.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()) // Allow all requests, rely on @PreAuthorize
                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(sess -> sess.sessionCreationPolicy(
                        org.springframework.security.config.http.SessionCreationPolicy.STATELESS))
                .httpBasic(basic -> {
                }); // For simplicity in testing, or remove if using JWT

        return http.build();
    }

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
        configuration.setAllowedOriginPatterns(java.util.List.of("*"));
        configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(java.util.List.of("*"));
        configuration.setAllowCredentials(true);
        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Stellt den AuthenticationManager bereit.
     *
     * @param authConfig Die Authentifizierungs-Konfiguration.
     * @return Der AuthenticationManager.
     * @throws Exception Bei Fehlern.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
