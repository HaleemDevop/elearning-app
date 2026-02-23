package com.haleem.elearning.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.haleem.elearning.repository.UserRepository;
import com.haleem.elearning.entity.User;

import java.io.IOException;
import java.util.Optional;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // ✅ Allow login, register and static files
        if (path.contains("/users/login") ||
                path.contains("/users/register") ||
                path.endsWith(".html") ||
                path.endsWith(".js") ||
                path.endsWith(".css")) {

            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        // ❌ No token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String token = authHeader.substring(7);

        // ❌ Invalid token
        if (!jwtUtil.validateToken(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String email = jwtUtil.extractEmail(token);
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        User user = userOpt.get();

        // 🔒 ADMIN only → Add/Delete Course
        if ((request.getMethod().equals("POST") || request.getMethod().equals("DELETE"))
                && path.contains("/courses")
                && !user.getRole().equals("ADMIN")) {

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 🔒 STUDENT only → Enroll
        if (path.contains("/enrollments")
                && request.getMethod().equals("POST")
                && !user.getRole().equals("STUDENT")) {

            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        filterChain.doFilter(request, response);
    }
}