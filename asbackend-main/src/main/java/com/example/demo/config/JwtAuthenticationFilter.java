package com.example.demo.config;

import com.example.demo.entity.Users;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        // Skip JWT validation for public endpoints
        String requestPath = request.getRequestURI();
        System.out.println("JWT Filter processing: " + requestPath);
        
        if (isPublicEndpoint(requestPath)) {
            System.out.println("Skipping JWT validation for public endpoint: " + requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");

        // If no auth header, just continue - let controllers handle authorization
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("ℹ️ No Authorization header found for: " + requestPath + " - continuing without authentication");
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            Map<String, Object> claims = jwtService.decodeToken(token);
            String email = (String) claims.get("email");
            String role = (String) claims.get("role");

            System.out.println("🔍 Decoding token for user: " + email);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Optional<Users> userOpt = userRepository.findByEmail(email);
                if (userOpt.isPresent()) {
                    Users user = userOpt.get();

                    // ✅ Check if user is suspended or not active
                    if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                        System.out.println("🚫 User account is not active: " + email + " (Status: " + user.getStatus() + ")");
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write("{\"error\":\"Account suspended or inactive\",\"status\":\"" + user.getStatus() + "\"}");
                        return;
                    }

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                            );

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    System.out.println("✅ Authentication set in SecurityContext for user: " + email);
                } else {
                    System.out.println("⚠️ User not found in database: " + email);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ JWT token validation failed: " + e.getMessage());
            // Don't block the request - just log the error and continue
            // Controllers can handle authorization based on manual JWT extraction if needed
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicEndpoint(String requestPath) {
        // Debug logging to see what paths are being processed
        System.out.println("JWT Filter checking path: " + requestPath);
        
        boolean isPublic = requestPath.equals("/health") ||
               requestPath.equals("/") ||
               requestPath.equals("/api/users/register") ||
               requestPath.equals("/api/users/verify-otp") ||
               requestPath.equals("/api/users/login") ||
               requestPath.equals("/api/users/refresh-token") ||
               requestPath.equals("/api/users/forgot-password") ||
               requestPath.equals("/api/users/reset-password") ||
               requestPath.equals("/api/payments/webhook") ||
               requestPath.startsWith("/api/test/") ||
               requestPath.startsWith("/api/products/") ||
               requestPath.startsWith("/swagger-ui") ||
               requestPath.startsWith("/v3/api-docs") ||
               requestPath.startsWith("/api-docs") ||
               requestPath.equals("/swagger.json") ||
               requestPath.equals("/swagger.yaml");
               
        System.out.println("Path " + requestPath + " is public: " + isPublic);
        return isPublic;
    }
}
