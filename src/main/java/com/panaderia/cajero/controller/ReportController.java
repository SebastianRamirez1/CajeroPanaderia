package com.panaderia.cajero.controller;

import com.panaderia.cajero.service.ReportService;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reportes")
    public String reports(@RequestParam(required = false) LocalDate startDate,
                          @RequestParam(required = false) LocalDate endDate,
                          Model model) {
        model.addAttribute("startDate", startDate != null ? startDate : LocalDate.now());
        model.addAttribute("endDate", endDate != null ? endDate : LocalDate.now());
        model.addAttribute("report", reportService.buildReport(startDate, endDate));
        return "reports";
    }
}
