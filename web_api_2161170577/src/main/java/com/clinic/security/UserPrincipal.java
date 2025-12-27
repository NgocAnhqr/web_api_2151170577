package com.clinic.security;

import com.clinic.entity.Doctor;
import com.clinic.entity.Patient;
import com.clinic.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Data
@AllArgsConstructor
public class UserPrincipal implements UserDetails {
    private Long id;
    private String email;
    @JsonIgnore
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
    private String roleName;

    public static UserPrincipal create(Patient patient) {
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_PATIENT"));
        return new UserPrincipal(
                patient.getId(),
                patient.getEmail(),
                patient.getPassword(),
                authorities,
                "PATIENT");
    }

    public static UserPrincipal create(Doctor doctor) {
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_DOCTOR"));
        return new UserPrincipal(
                doctor.getId(),
                doctor.getEmail(),
                doctor.getPassword(),
                authorities,
                "DOCTOR");
    }

    // For admin or other cases if needed
    public static UserPrincipal create(String email, String password, String role) {
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role));
        return new UserPrincipal(
                0L, // Dummy ID
                email,
                password,
                authorities,
                role);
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
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
