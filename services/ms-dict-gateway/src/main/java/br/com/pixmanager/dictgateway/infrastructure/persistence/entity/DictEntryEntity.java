package br.com.pixmanager.dictgateway.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Dados FICTÍCIOS: o DICT real é do BC. */
@Entity
@Table(name = "dict_entry")
public class DictEntryEntity {

    @Id
    private String key;
    @Column(name = "key_type", nullable = false)
    private String keyType;
    @Column(nullable = false)
    private String cid;
    @Column(nullable = false)
    private String ispb;
    @Column(nullable = false)
    private String branch;
    @Column(name = "account_number", nullable = false)
    private String accountNumber;
    @Column(name = "account_type", nullable = false)
    private String accountType;
    @Column(name = "owner_document", nullable = false)
    private String ownerDocument;
    @Column(name = "owner_name", nullable = false)
    private String ownerName;
    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    protected DictEntryEntity() {
    }

    public String getKey() { return key; }
    public String getKeyType() { return keyType; }
    public String getCid() { return cid; }
    public String getIspb() { return ispb; }
    public String getBranch() { return branch; }
    public String getAccountNumber() { return accountNumber; }
    public String getAccountType() { return accountType; }
    public String getOwnerDocument() { return ownerDocument; }
    public String getOwnerName() { return ownerName; }
    public Instant getRegisteredAt() { return registeredAt; }
}
