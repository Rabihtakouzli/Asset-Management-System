package de.uni_bremen.cs.swp.bokerfi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter, der bei jedem Request das JWT-Token prüft.
 * Wenn gültig, wird der Benutzer im SecurityContext authentifiziert.
 */
@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TokenAuthenticationFilter.class);

    private final UserDetailsService userDetailsService;
    private final TokenProvider tokenProvider;

    public TokenAuthenticationFilter(UserDetailsService userDetailsService,
            TokenProvider tokenProvider) {
        this.userDetailsService = userDetailsService;
        this.tokenProvider = tokenProvider;
    }

    /**
     * Prüft den Authorization-Header und validiert das Token.
     *
     * @param request     Der HTTP-Request.
     * @param response    Die HTTP-Response.
     * @param filterChain Die Filterkette.
     * @throws ServletException Bei Servlet-Fehlern.
     * @throws IOException      Bei I/O-Fehlern.
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Auth header missing or invalid format: {}", authHeader);
            filterChain.doFilter(request, response);
            return;
        }
        log.info("Received Token: {}", authHeader.substring(7));

        try {
            final String token = authHeader.substring(7);

            if (tokenProvider.validateToken(token)) {
                String email = tokenProvider.getUserUsernameFromToken(token);

                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = this.userDetailsService.loadUserByUsername(email);

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } else {
                log.warn("Invalid JWT token");
            }
        } catch (Exception e) {
            log.error("Token authentication failed: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
