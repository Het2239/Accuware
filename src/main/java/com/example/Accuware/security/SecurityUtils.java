package com.example.Accuware.security;

import com.example.Accuware.entity.Staff;
import com.example.Accuware.exception.UnauthorizedAccessException;
import com.example.Accuware.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
// security/SecurityUtils.java
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final StaffRepository staffRepository;

    public Staff getCurrentStaff() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return staffRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedAccessException(
                        "Authenticated staff not found"));
    }

    public Integer getCurrentStaffId() {
        return getCurrentStaff().getStaffId();
    }
}
