package com.panaderia.cajero.controller;

import com.panaderia.cajero.service.DashboardService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DashboardService dashboardService;

    public HomeController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String home(Model model, Principal principal) {
        model.addAttribute("metrics", dashboardService.getDashboardMetrics());
        model.addAttribute("username", principal.getName());
        return "dashboard";
    }
}
