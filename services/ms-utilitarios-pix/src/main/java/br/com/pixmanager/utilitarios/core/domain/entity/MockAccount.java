package br.com.pixmanager.utilitarios.core.domain.entity;

import java.math.BigDecimal;
import java.util.UUID;

/** Conta fictícia (SPEC 04). Os mesmos ids e documentos estão no seed do banco do ms-pix-manager. */
public record MockAccount(UUID accountId, String name, String documentType, String document, String ispb, String branch, String number,
                          String type, BigDecimal initialBalance, String keyType, String key) {

    public static java.util.List<MockAccount> dataset(String ispb) {
        return java.util.List.of(
                new MockAccount(UUID.fromString("00000000-0000-0000-0000-000000000001"), "Fulano de Tal", "CPF", "52998224725", ispb,
                        "0001", "100001", "CACC", new BigDecimal("10000.00"), "EVP", "123e4567-e89b-42d3-a456-426655440000"),
                new MockAccount(UUID.fromString("00000000-0000-0000-0000-000000000002"), "Minha Conta Teste", "CPF", "39053344705", ispb,
                        "0001", "100002", "CACC", new BigDecimal("0.00"), "EMAIL", "minha.conta@example.com"));
    }
}
