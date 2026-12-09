package com.martialartssystem.security;

import com.martialartssystem.enums.RoleCode;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.model.iam.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lưu trữ thông tin định danh gọn nhẹ trong SecurityContext/Session,
 * tránh giữ trực tiếp JPA Entity để không gặp lỗi serialize hoặc LazyInitializationException.
 */
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final UserStatus status;
    private final Set<RoleCode> roleCodes;
    private final List<GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.fullName = user.getFullName();
        this.status = user.getStatus();
        this.roleCodes = user.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getCode())
                .collect(Collectors.toUnmodifiableSet());
        this.authorities = this.roleCodes.stream()
                .map(roleCode -> (GrantedAuthority) new SimpleGrantedAuthority(roleCode.name()))
                .toList();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Set<RoleCode> getRoleCodes() {
        return roleCodes;
    }

    public boolean hasRole(RoleCode roleCode) {
        return roleCodes.contains(roleCode);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return status != UserStatus.LOCKED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return status == UserStatus.ACTIVE;
    }
}
