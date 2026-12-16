package br.com.pixmanager.ledger.api.rest.account.dto.response;

import br.com.pixmanager.ledger.core.domain.entity.Account;

import java.util.UUID;

public record AccountResponse(UUID accountId, String holderName, String balance, String held, String available) {

    public static AccountResponse of(Account account) {
        return new AccountResponse(account.accountId(), account.holderName(), account.balance().toPlainString(),
                account.held().toPlainString(), account.available().toPlainString());
    }
}
