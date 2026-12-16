package br.com.pixmanager.dictgateway.core.domain.entity;

import java.time.Instant;

public record DictEntry(String key, String keyType, String cid, String ispb, String branch, String account, String accountType,
                        String ownerDocument, String ownerName, Instant registeredAt) {

    public boolean sameOwnerAndAccount(DictEntry other) {
        return ownerDocument.equals(other.ownerDocument) && ispb.equals(other.ispb) && account.equals(other.account)
                && branch.equals(other.branch);
    }
}
