package com.ecommerce.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Application-wide security configuration that defines authentication and authorization rules.
 * This class extends WebSecurityConfigurerAdapter to customize the default security configuration
 * for the application.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtRequestFilter jwtRequestFilter;

    /**
     * Configures HTTP security settings:
     * - Disables CSRF for REST API
     * - Sets stateless session management
     * - Configures public endpoints
     * - Secures other endpoints
     * - Adds JWT filter before UsernamePasswordAuthenticationFilter
     *
     * @param http The HttpSecurity to configure
     * @throws Exception if an error occurs during configuration
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Disable CSRF for REST API
            .csrf().disable()
            
            // Set unauthorized requests exception handler
            .exceptionHandling().authenticationEntryPoint(jwtAuthenticationEntryPoint).and()
            
            // Set session management to stateless
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
            
            // Configure request authorization
            .authorizeRequests()
                // Public endpoints
                .antMatchers("/api/auth/**", "/api/public/**", "/actuator/health").permitAll()
                .antMatchers("/api/documentation/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // Secured API endpoints by role
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/management/**").hasAnyRole("ADMIN", "MANAGER")
                
                // All other endpoints require authentication
                .anyRequest().authenticated();
        
        // Add JWT token filter
        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        
        // TODO: Add additional security configurations as needed for production environment
    }

    /**
     * Creates and configures password encoder bean.
     * Uses BCrypt password encoder with strength factor of 12.
     *
     * @return PasswordEncoder bean
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Using BCrypt with stronger strength (12)
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Exposes authentication manager bean for use in other components.
     *
     * @return AuthenticationManager bean
     * @throws Exception if an error occurs creating the authentication manager
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
    
    /**
     * Configure global authentication manager with user details service and password encoder.
     * This is a placeholder - actual implementation will use a UserDetailsService from user-management module.
     *
     * @param auth The AuthenticationManagerBuilder to configure
     * @throws Exception if an error occurs during configuration
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // FIXME: This is a placeholder. Authentication should be configured with
        // an actual UserDetailsService implementation from the user-management module
        // Example:
        // auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
        
        // This will be replaced when integrating with the user-management module
        auth.inMemoryAuthentication()
            .withUser("admin")
            .password(passwordEncoder().encode("admin"))
            .roles("ADMIN");
    }
}