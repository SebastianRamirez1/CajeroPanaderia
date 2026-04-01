package com.panaderia.cajero.repository;

import com.panaderia.cajero.model.Sale;
import com.panaderia.cajero.model.SaleStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @EntityGraph(attributePaths = {"soldBy"})
    List<Sale> findTop10ByStatusOrderByPaidAtDesc(SaleStatus status);

    @EntityGraph(attributePaths = {"soldBy"})
    List<Sale> findByStatusAndPaidAtBetween(SaleStatus status, LocalDateTime start, LocalDateTime end);

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Sale> findByStatusOrderByCreatedAtAsc(SaleStatus status);

    @Query("""
            select coalesce(sum(s.total), 0)
            from Sale s
            where s.status = :status and s.paidAt between :start and :end
            """)
    java.math.BigDecimal sumTotalBetween(SaleStatus status, LocalDateTime start, LocalDateTime end);
}
