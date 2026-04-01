package com.panaderia.cajero.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class CashSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "opened_by_id")
    private UserAccount openedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closed_by_id")
    private UserAccount closedBy;

    @Column(nullable = false)
    private LocalDateTime openedAt;

    private LocalDateTime closedAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal openingBase;

    @Column(precision = 12, scale = 2)
    private BigDecimal closingAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CashSessionStatus status;

    @Column(length = 500)
    private String notes;

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public UserAccount getOpenedBy() {
        return openedBy;
    }

    public UserAccount getClosedBy() {
        return closedBy;
    }

    public LocalDateTime getOpenedAt() {
        return openedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public BigDecimal getOpeningBase() {
        return openingBase;
    }

    public BigDecimal getClosingAmount() {
        return closingAmount;
    }

    public CashSessionStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setOpenedBy(UserAccount openedBy) {
        this.openedBy = openedBy;
    }

    public void setClosedBy(UserAccount closedBy) {
        this.closedBy = closedBy;
    }

    public void setOpenedAt(LocalDateTime openedAt) {
        this.openedAt = openedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public void setOpeningBase(BigDecimal openingBase) {
        this.openingBase = openingBase;
    }

    public void setClosingAmount(BigDecimal closingAmount) {
        this.closingAmount = closingAmount;
    }

    public void setStatus(CashSessionStatus status) {
        this.status = status;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
