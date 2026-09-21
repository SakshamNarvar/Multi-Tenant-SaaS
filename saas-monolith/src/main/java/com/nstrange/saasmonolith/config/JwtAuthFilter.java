package com.nstrange.saasmonolith.config;

import com.nstrange.saasmonolith.service.AuthUserServiceImpl;
import com.nstrange.saasmonolith.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthUserServiceImpl authUserService;

    public JwtAuthFilter(JwtService jwtService, AuthUserServiceImpl authUserService) {
        this.jwtService = jwtService;
        this.authUserService = authUserService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        log.info("JwtAuthFilter: Processing request.");
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("JwtAuthFilter: No Bearer token found in the request.");
            filterChain.doFilter(request, response);
            return;
        }

        log.info("JwtAuthFilter: Bearer token found in the request.");
        String token = authHeader.substring(7);
        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (ExpiredJwtException e) {
            log.error("JwtAuthFilter: Token has expired");
            response.setHeader("X-Token-Expired", "true");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token has expired");
            return;
        } catch (JwtException e) {
            log.error("JwtAuthFilter: Invalid token");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid token");
            return;
        }

        log.info("JwtAuthFilter: Email extracted from token: {}", email);

        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("JwtAuthFilter: No authentication found in context, proceeding to validate token.");
            UserDetails userDetails = authUserService.loadUserByUsername(email);
            if (jwtService.validateToken(token, userDetails)) {
                log.info("JwtAuthFilter: Token is valid, setting authentication in context.");
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info("JwtAuthFilter: Authentication set in context for user: {}", email);
            }
        }
        filterChain.doFilter(request, response);
        log.info("JwtAuthFilter: Request processing completed.");
    }
}