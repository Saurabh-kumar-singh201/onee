package com.onoe.election.security;

import com.onoe.election.model.Officer;
import com.onoe.election.repository.OfficerRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final OfficerRepository officerRepository;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/officers/login",
            "/api/users/",
            "/api/voters/login",
            "/api/voters/check-aadhar",
            "/api/states/",
            "/api/pcs/",
            "/api/acs/",
            "/api/mobility-booths/",
            "/api/dashboard/eci-stats",
            "/api/polling-booth-officers/login",
            "/"
    );

    public JwtAuthFilter(JwtUtil jwtUtil, OfficerRepository officerRepository) {
        this.jwtUtil = jwtUtil;
        this.officerRepository = officerRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);

        if (token != null && jwtUtil.validateToken(token)) {
            String userId = jwtUtil.extractUserId(token);
            Optional<Officer> officerOpt = officerRepository.findById(userId);

            if (officerOpt.isPresent()) {
                Officer officer = officerOpt.get();
                List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + officer.getRole()));
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(officer, null, authorities);
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }
}
