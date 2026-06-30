package org.example.ivynotes.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 用户详情（实现 Spring Security UserDetails） */
@Getter
public class JwtUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String password;
    private final String realName;
    private final String roleCode;
    private final boolean enabled;
    private final List<GrantedAuthority> authorities;

    public JwtUserDetails(Long userId, String username, String password, String realName,
                          String roleCode, boolean enabled, List<String> perms) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.roleCode = roleCode;
        this.enabled = enabled;
        this.authorities = perms.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
    @Override
    public boolean isEnabled() { return enabled; }
}

