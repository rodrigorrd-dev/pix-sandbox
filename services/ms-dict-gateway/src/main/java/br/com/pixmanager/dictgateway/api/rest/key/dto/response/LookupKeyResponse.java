package br.com.pixmanager.dictgateway.api.rest.key.dto.response;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;

import java.time.Instant;

public record LookupKeyResponse(Owner owner, Account account, Instant ownershipDate) {

    public record Owner(String document, String name) {}

    public record Account(String ispb, String branch, String number, String type) {}

    public static LookupKeyResponse of(DictEntry e) {
        return new LookupKeyResponse(new Owner(e.ownerDocument(), e.ownerName()),
                new Account(e.ispb(), e.branch(), e.account(), e.accountType()), e.registeredAt());
    }
}
