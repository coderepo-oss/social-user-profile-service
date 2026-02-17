package com.microservices.userprofileservice.config;

import com.microservices.userprofileservice.exception.SocialConnectException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final List<String> publicEndPoints = List.of("/users");

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.contains("/media")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("missing JWT..");
            return;
        }
        try {
            if (SecurityContextHolder.getContext().getAuthentication() == null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateJwt(token)) {
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(jwtUtil.getUsername(token), null, null);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    throw new SocialConnectException("INVALID JWT.");
                }
            }
        } catch (SocialConnectException exception) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(exception.getMessage());
            return;
        } catch (Exception e) {
            throw new SocialConnectException("UserProfileService :: CustomJwtException :: JwtFilter :: doFilterInternal :: failed validating jwt :: " + e.getMessage());
        }
        filterChain.doFilter(request, response);
    }
}
