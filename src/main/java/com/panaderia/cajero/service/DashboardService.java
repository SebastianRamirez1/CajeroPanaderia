package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.DashboardMetrics;
import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.model.SaleStatus;
import com.panaderia.cajero.repository.ProductRepository;
import com.panaderia.cajero.repository.SaleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CashSessionService cashSessionService;

    public DashboardService(SaleRepository saleRepository,
                            ProductRepository productRepository,
                            CashSessionService cashSessionService) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.cashSessionService = cashSessionService;
    }

    public DashboardMetrics getDashboardMetrics() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);

        List<Sale> todaySales = saleRepository.findByStatusAndPaidAtBetween(SaleStatus.PAGADA, start, end);
        BigDecimal todayRevenue = todaySales.stream()
                .map(Sale::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardMetrics(
                todayRevenue,
                todaySales.size(),
                productRepository.findByActiveTrueOrderByNameAsc().size(),
                saleRepository.findTop10ByStatusOrderByPaidAtDesc(SaleStatus.PAGADA),
                cashSessionService.getOpenSessionSummary().orElse(null)
        );
    }
}
