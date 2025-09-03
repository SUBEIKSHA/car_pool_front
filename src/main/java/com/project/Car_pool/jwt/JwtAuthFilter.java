package com.project.Car_pool.jwt;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.project.Car_pool.model.User;
import com.project.Car_pool.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            String email = jwtUtil.extractEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                User user = userRepository.findByEmail(email).orElse(null);
                if (user != null && !jwtUtil.isTokenExpired(token)) {
                	UserDetails userDetails = org.springframework.security.core.userdetails.User
                	        .withUsername(user.getEmail())
                	        .password(user.getPassword()) // hashed password
                	        .authorities(user.getAuthorities())
                	        .build();

                	UsernamePasswordAuthenticationToken authToken =
                	        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                	authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                	SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }

        // ✅ No compilation error now
        filterChain.doFilter(request, response);
    }
}