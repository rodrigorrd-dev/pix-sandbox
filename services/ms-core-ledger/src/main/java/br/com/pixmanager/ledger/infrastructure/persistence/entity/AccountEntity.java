package br.com.pixmanager.ledger.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/** Saldo só muda pelos UPDATEs atômicos do repositório; por isso não há setters. */
@Entity
@Table(name = "account")
public class AccountEntity {

    @Id
    private UUID id;
    @Column(name = "holder_name", nullable = false)
    private String holderName;
    @Column(nullable = false)
    private BigDecimal balance;
    @Column(nullable = false)
    private BigDecimal held;
    @Column(nullable = false)
    private boolean active;

    protected AccountEntity() {
    }

    public UUID getId() { return id; }
    public String getHolderName() { return holderName; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getHeld() { return held; }
    public boolean isActive() { return active; }
}
