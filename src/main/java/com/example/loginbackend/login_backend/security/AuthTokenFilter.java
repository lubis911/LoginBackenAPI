package com.example.loginbackend.login_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class AuthTokenFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String headerAuth = request.getHeader("Authorization");

        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {

            String token = headerAuth.substring(7);

            // 🔍 DEBUG
            System.out.println("TOKEN: " + token);

            if (jwtUtils.validateToken(token)) {

                String email = jwtUtils.getEmailFromToken(token);

                System.out.println("EMAIL FROM TOKEN: " + email);

                // 🔥 INI KUNCI FIX 403
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                null
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                System.out.println("TOKEN INVALID");
            }
        } else {
            System.out.println("NO TOKEN");
        }

        filterChain.doFilter(request, response);
    }
}