package com.ecommerce.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * JwtAuthenticationEntryPoint is responsible for handling unauthorized requests.
 * It implements Spring Security's AuthenticationEntryPoint interface to commence
 * an authentication scheme when a user tries to access a secured resource without
 * proper authentication.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

    private static final long serialVersionUID = -7858869558953243875L;
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    /**
     * This method is invoked when a user tries to access a secured REST resource without proper authentication.
     * It sends a 401 Unauthorized response to the client.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param authException the authentication exception that triggered this method
     * @throws IOException if an I/O error occurs
     * @throws ServletException if a servlet error occurs
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        
        logger.error("Unauthorized access attempt: {}", authException.getMessage());
        
        // Send 401 Unauthorized response
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, 
                "Unauthorized: Authentication token is missing or invalid");
        
        // Alternative approach: Send JSON response
        /* 
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"Authentication token is missing or invalid\"}");
        */
    }
}