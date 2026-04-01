package com.panaderia.cajero.controller;

import com.panaderia.cajero.config.AppProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DatabaseController {

    private final AppProperties appProperties;

    public DatabaseController(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @GetMapping("/base-datos")
    public String databaseInfo(Model model) {
        if (!appProperties.isDatabaseConsoleEnabled()) {
            return "redirect:/";
        }
        model.addAttribute("jdbcUrl", "jdbc:h2:file:./data/cajero-dev");
        model.addAttribute("username", "sa");
        model.addAttribute("password", "");
        return "database-info";
    }
}
