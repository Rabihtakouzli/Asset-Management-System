package de.uni_bremen.cs.swp.bokerfi.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Filter zum Loggen eingehender HTTP-Requests und der Antworten.
 * Hilft beim Debuggen der API-Aufrufe.
 */
@Component
public class RequestLoggingFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    /**
     * Fängt den Request ab, loggt ihn, führt ihn aus und loggt die Antwort.
     *
     * @param request  Der eingehende Request.
     * @param response Die ausgehende Antwort.
     * @param chain    Die Filter-Kette.
     * @throws IOException      Bei Ein-/Ausgabe-Fehlern.
     * @throws ServletException Bei Servlet-Fehlern.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        log.info(">>> REQUEST: {} {} - Query: {}", req.getMethod(), req.getRequestURI(), req.getQueryString());

        chain.doFilter(request, response);

        log.info("<<< RESPONSE: {} {} - Status: {}", req.getMethod(), req.getRequestURI(), res.getStatus());
    }
}
