package com.example.ratingapi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenValidator tokenValidator;

    public JwtAuthenticationFilter(JwtTokenValidator tokenValidator) {
        this.tokenValidator = tokenValidator;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
                                    throws ServletException, IOException {
        System.out.println("🛡️ JwtAuthenticationFilter TRIGGERED");

        // 1. Get the Authorization header
        String header = request.getHeader("Authorization");

        // 2. Check if it's missing or not a Bearer token
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Skip, no auth info
            return;
        }

        // 3. Remove "Bearer " prefix and extract raw token
        String token = header.substring(7);

        try {
            // 1. Validate the token and get user info
            Authentication authentication = tokenValidator.getAuthentication(token);

            // 2. Cast to concrete class so we can call setDetails(...)
            if (authentication instanceof UsernamePasswordAuthenticationToken authToken) {
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Unauthorized: Invalid or expired token");
            return;
        }

        // 7. Continue to controller
        filterChain.doFilter(request, response);
    }
}
