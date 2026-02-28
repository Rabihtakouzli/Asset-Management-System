package de.uni_bremen.cs.swp.bokerfi.security;

import de.uni_bremen.cs.swp.bokerfi.model.User;
import de.uni_bremen.cs.swp.bokerfi.persistence.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lädt Benutzerdaten für die Spring Security Authentifizierung.
 * Implementiert das UserDetailsService Interface.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Konstruktor.
     *
     * @param userRepository Das Benutzer-Repository.
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Lädt einen Benutzer anhand der E-Mail-Adresse.
     *
     * @param email Die E-Mail des Benutzers.
     * @return Die UserDetails für Spring Security.
     * @throws UsernameNotFoundException Wenn der Benutzer nicht gefunden wird.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("User is inactive");
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }
}
