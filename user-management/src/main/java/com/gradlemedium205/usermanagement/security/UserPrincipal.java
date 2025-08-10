package com.gradlemedium205.usermanagement.security;

import com.gradlemedium205.usermanagement.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Custom UserDetails implementation for Spring Security
 * This class wraps the application's User entity and provides necessary information
 * for Spring Security authentication and authorization.
 */
public class UserPrincipal implements UserDetails {
    private Long id;
    private String username;
    private String email;
    private String password;
    private boolean enabled;
    private Collection<? extends GrantedAuthority> authorities;

    /**
     * Private constructor for UserPrincipal
     */
    private UserPrincipal(Long id, String username, String email, String password,
                         boolean enabled, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.enabled = enabled;
        this.authorities = authorities;
    }

    /**
     * Creates a UserPrincipal from User entity and a list of role names
     * 
     * @param user The user entity
     * @param roles List of role names
     * @return A new UserPrincipal
     */
    public static UserPrincipal create(User user, List<String> roles) {
        List<GrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());

        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getEnabled(),
                authorities
        );
    }

    /**
     * Get user ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Get user email
     */
    public String getEmail() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // Account expiration is not implemented
    }

    @Override
    public boolean isAccountNonLocked() {
        // Account is locked if it's not enabled
        return enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Credential expiration is not implemented
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPrincipal that = (UserPrincipal) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}