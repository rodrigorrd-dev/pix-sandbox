package br.com.pixmanager.ledger.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "posting")
public class PostingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "account_id", nullable = false)
    private UUID accountId;
    @Column(nullable = false)
    private BigDecimal amount;
    @Column(nullable = false)
    private String direction;
    @Column(nullable = false)
    private String reference;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected PostingEntity() {
    }

    public UUID getAccountId() { return accountId; }
    public BigDecimal getAmount() { return amount; }
    public String getDirection() { return direction; }
    public String getReference() { return reference; }
    public Instant getCreatedAt() { return createdAt; }
}
