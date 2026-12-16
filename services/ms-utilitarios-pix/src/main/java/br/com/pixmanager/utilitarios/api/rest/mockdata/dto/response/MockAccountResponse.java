package br.com.pixmanager.utilitarios.api.rest.mockdata.dto.response;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;

import java.util.UUID;

public record MockAccountResponse(UUID accountId, String name, String documentType, String document, String ispb, String branch,
                                  String number, String type, String keyType, String key) {

    public static MockAccountResponse of(MockAccount a) {
        return new MockAccountResponse(a.accountId(), a.name(), a.documentType(), a.document(), a.ispb(), a.branch(), a.number(),
                a.type(), a.keyType(), a.key());
    }
}
