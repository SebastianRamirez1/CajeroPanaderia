package com.panaderia.cajero.api;

import com.panaderia.cajero.dto.ReportMetrics;
import com.panaderia.cajero.service.ReportService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportApiController {

    private final ReportService reportService;

    public ReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(@RequestParam(required = false) LocalDate startDate,
                                       @RequestParam(required = false) LocalDate endDate) {
        ReportMetrics report = reportService.buildReport(startDate, endDate);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("revenue", report.getRevenueRange());
        response.put("salesCount", report.getSalesCount());
        response.put("averageTicket", report.getAverageTicket());
        response.put("recentSessions", report.getRecentSessions().stream().map(session -> {
            Map<String, Object> sessionResponse = new LinkedHashMap<>();
            sessionResponse.put("code", session.getCode());
            sessionResponse.put("status", session.getStatus());
            sessionResponse.put("openedAt", session.getOpenedAt());
            sessionResponse.put("closedAt", session.getClosedAt());
            return sessionResponse;
        }).toList());
        return response;
    }
}
