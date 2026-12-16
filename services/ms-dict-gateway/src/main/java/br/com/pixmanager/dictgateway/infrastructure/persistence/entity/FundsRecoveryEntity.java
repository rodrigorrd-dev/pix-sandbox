package br.com.pixmanager.dictgateway.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "funds_recovery")
public class FundsRecoveryEntity {

    @Id
    private String id;
    @Column(name = "end_to_end_id", nullable = false)
    private String endToEndId;
    @Column(nullable = false)
    private boolean cancelled;

    protected FundsRecoveryEntity() {
    }

    public FundsRecoveryEntity(String id, String endToEndId) {
        this.id = id;
        this.endToEndId = endToEndId;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public boolean isCancelled() { return cancelled; }
}
