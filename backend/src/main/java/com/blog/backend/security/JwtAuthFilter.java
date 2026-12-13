package com.blog.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    // This method runs for EVERY request, before it reaches a controller
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // 1. Look for the header:  Authorization: Bearer <token>
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                // 2. Cut off "Bearer " (7 characters) and check the token
                Claims claims = jwtService.parse(header.substring(7));
                String role = claims.get("role", String.class);

                // 3. Make an "Authentication" object: who is logged in + their role
                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(),   // the email
                        null,                  // no password needed any more
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));

                // 4. Put it in the "box" that holds who is logged in for this request
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (JwtException | IllegalArgumentException e) {
                // Fake or expired token: do nothing. The user stays "not logged in".
            }
        }

        // 5. Let the request continue to the next step
        chain.doFilter(request, response);
    }
}