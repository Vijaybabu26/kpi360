package com.kpi360.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import com.kpi360.model.AuthSession;
import com.kpi360.repository.AuthSessionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private AuthSessionRepository authSessionRepository;

    @Value("${jwt.secret}")
    private String SECRET_KEY;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // Skip authentication for public endpoints
        String requestURI = request.getRequestURI();
        if (requestURI.equals("/company/login") || 
            requestURI.equals("/company/register") || 
            requestURI.equals("/company/refresh")) {
            filterChain.doFilter(request, response);
            return;
        }

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY)
                        .parseClaimsJws(token)
                        .getBody();

                String email = claims.getSubject();
                if (email != null) {
                    // Validate token in auth_session
                    AuthSession session = authSessionRepository.findByAuthtoken(token)
                            .orElseThrow(() -> new RuntimeException("Invalid token"));
                    if ("ACCESS".equals(session.getAuthtokenType()) && 
                        session.isAuthisActive() && 
                        !session.getAuthexpiresOn().isBefore(LocalDateTime.now())) {
                        // Update last accessed
                        session.setAuthlastAccessed(LocalDateTime.now());
                        authSessionRepository.save(session);

                        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                email, null, null);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}