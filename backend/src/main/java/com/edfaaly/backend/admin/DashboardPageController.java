package com.edfaaly.backend.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * بيوجّه /dashboard و /dashboard/ لصفحة لوحة التحكم الثابتة (static index.html).
 */
@Controller
public class DashboardPageController {

    @GetMapping({"/dashboard", "/dashboard/"})
    public String dashboard() {
        return "redirect:/dashboard/index.html";
    }
}
