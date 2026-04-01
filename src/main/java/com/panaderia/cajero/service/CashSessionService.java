package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.CashSessionSummary;
import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.CashSessionStatus;
import com.panaderia.cajero.model.SaleStatus;
import com.panaderia.cajero.model.UserAccount;
import com.panaderia.cajero.repository.CashSessionRepository;
import com.panaderia.cajero.repository.SaleRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CashSessionService {

    private final CashSessionRepository cashSessionRepository;
    private final SaleRepository saleRepository;

    public CashSessionService(CashSessionRepository cashSessionRepository, SaleRepository saleRepository) {
        this.cashSessionRepository = cashSessionRepository;
        this.saleRepository = saleRepository;
    }

    public Optional<CashSession> findOpenSession() {
        return cashSessionRepository.findFirstByStatusOrderByOpenedAtDesc(CashSessionStatus.ABIERTA);
    }

    public Optional<CashSessionSummary> getOpenSessionSummary() {
        return findOpenSession().map(session -> new CashSessionSummary(
                session,
                saleRepository.sumTotalBetween(SaleStatus.PAGADA, session.getOpenedAt(), LocalDateTime.now())
        ));
    }

    @Transactional
    public CashSession openSession(BigDecimal baseAmount, String notes, UserAccount user) {
        if (findOpenSession().isPresent()) {
            throw new IllegalStateException("Ya existe una caja abierta");
        }

        CashSession session = new CashSession();
        session.setCode("TURNO-" + DateTimeFormatter.ofPattern("yyyyMMddHHmm").format(LocalDateTime.now()));
        session.setOpenedAt(LocalDateTime.now());
        session.setOpenedBy(user);
        session.setOpeningBase(baseAmount);
        session.setStatus(CashSessionStatus.ABIERTA);
        session.setNotes(notes);
        return cashSessionRepository.save(session);
    }

    @Transactional
    public CashSession closeSession(BigDecimal closingAmount, String notes, UserAccount user) {
        CashSession session = findOpenSession()
                .orElseThrow(() -> new IllegalStateException("No hay una caja abierta"));

        session.setClosedAt(LocalDateTime.now());
        session.setClosedBy(user);
        session.setClosingAmount(closingAmount);
        session.setStatus(CashSessionStatus.CERRADA);
        if (notes != null && !notes.isBlank()) {
            session.setNotes(notes);
        }
        return cashSessionRepository.save(session);
    }
}
