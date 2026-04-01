package com.panaderia.cajero.repository;

import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.CashSessionStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CashSessionRepository extends JpaRepository<CashSession, Long> {

    @EntityGraph(attributePaths = {"openedBy", "closedBy"})
    Optional<CashSession> findFirstByStatusOrderByOpenedAtDesc(CashSessionStatus status);

    @EntityGraph(attributePaths = {"openedBy", "closedBy"})
    List<CashSession> findTop10ByOrderByOpenedAtDesc();
}
