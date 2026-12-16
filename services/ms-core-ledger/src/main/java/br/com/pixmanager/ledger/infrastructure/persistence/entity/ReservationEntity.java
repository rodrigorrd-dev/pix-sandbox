package br.com.pixmanager.ledger.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "reservation")
public class ReservationEntity {

    @Id
    @Column(name = "idempotency_key")
    private String idempotencyKey;
    @Column(name = "ledger_ref", nullable = false)
    private String ledgerRef;
    @Column(name = "account_id", nullable = false)
    private UUID accountId;
    @Column(nullable = false)
    private BigDecimal amount;
    private String purpose;
    @Column(nullable = false)
    private String status;

    protected ReservationEntity() {
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public String getLedgerRef() { return ledgerRef; }
    public UUID getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public String getPurpose() { return purpose; }
    public String getStatus() { return status; }
}
