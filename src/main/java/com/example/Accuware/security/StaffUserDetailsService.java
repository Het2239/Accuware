package com.example.Accuware.security;

import com.example.Accuware.entity.Staff;
import com.example.Accuware.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// security/StaffUserDetailsService.java
@Service
@RequiredArgsConstructor
public class StaffUserDetailsService implements UserDetailsService {

    private final StaffRepository staffRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Staff staff = staffRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Staff not found: " + username));

        return User.builder()
                .username(staff.getUsername())
                .password(staff.getPasswordHash())
                .roles(staff.getRole())    // uses actual role from DB
                .build();
    }
}
