package com.edfaaly.backend.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints لوحة تحكم الإدارة (Web Dashboard).
 * محمية بـ ROLE_ADMIN في SecurityConfig - الأدمن بيسجل دخوله من /api/auth/login زي أي مستخدم.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public AdminDtos.AdminStatsResponse stats() {
        return adminService.getStats();
    }

    @GetMapping("/tables")
    public AdminDtos.AdminTablesResponse tables() {
        return adminService.getTables();
    }
}
