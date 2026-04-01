package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.ReportMetrics;
import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.model.SaleStatus;
import com.panaderia.cajero.repository.CashSessionRepository;
import com.panaderia.cajero.repository.SaleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final CashSessionRepository cashSessionRepository;

    public ReportService(SaleRepository saleRepository, CashSessionRepository cashSessionRepository) {
        this.saleRepository = saleRepository;
        this.cashSessionRepository = cashSessionRepository;
    }

    public ReportMetrics buildReport(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now();
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);

        List<Sale> sales = saleRepository.findByStatusAndPaidAtBetween(SaleStatus.PAGADA, startDateTime, endDateTime);
        BigDecimal revenue = sales.stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = sales.isEmpty()
                ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(sales.size()), 2, RoundingMode.HALF_UP);
        List<CashSession> sessions = cashSessionRepository.findTop10ByOrderByOpenedAtDesc();

        return new ReportMetrics(revenue, sales.size(), average, sales, sessions);
    }
}
