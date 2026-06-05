package com.auratrack.security;
import com.auratrack.entity.Role;
import com.auratrack.entity.User;
import lombok.Getter;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.*;
@Getter
public class UserPrincipal implements UserDetails {
    private final Long id;
    private final String fullName;
    private final Role role;
    private final String email;
    private final String password;
    private final boolean active;
    private final boolean mustChangePassword;
    private final LocalDateTime lockedUntil;
    private final Long institutionId;
    private final String institutionName;
    private final String initials;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.role = user.getRole();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.active = user.isActive();
        this.mustChangePassword = user.isMustChangePassword();
        this.lockedUntil = user.getLockedUntil();
        this.institutionId = user.getInstitution() != null ? user.getInstitution().getId() : null;
        this.institutionName = user.getInstitution() != null ? user.getInstitution().getName() : "Platform";
        this.initials = user.getInitials();
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() {
        if (lockedUntil == null) return true;
        return lockedUntil.isBefore(LocalDateTime.now());
    }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}
