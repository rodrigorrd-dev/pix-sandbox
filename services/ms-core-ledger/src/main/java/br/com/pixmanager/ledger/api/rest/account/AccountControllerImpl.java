package br.com.pixmanager.ledger.api.rest.account;

import br.com.pixmanager.ledger.api.rest.account.dto.request.OpenAccountRequest;
import br.com.pixmanager.ledger.api.rest.account.dto.response.AccountResponse;
import br.com.pixmanager.ledger.api.rest.account.dto.response.PostingResponse;
import br.com.pixmanager.ledger.core.port.in.account.OpenAccountUseCase;
import br.com.pixmanager.ledger.core.port.in.account.QueryAccountUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class AccountControllerImpl implements AccountController {

    private final OpenAccountUseCase openAccount;
    private final QueryAccountUseCase accounts;

    public AccountControllerImpl(OpenAccountUseCase openAccount, QueryAccountUseCase accounts) {
        this.openAccount = openAccount;
        this.accounts = accounts;
    }

    @Override
    public ResponseEntity<AccountResponse> open(OpenAccountRequest request) {
        return ResponseEntity.ok(AccountResponse.of(
                openAccount.open(request.accountId(), request.holderName(), request.initialBalance())));
    }

    @Override
    public ResponseEntity<AccountResponse> get(UUID id) {
        return ResponseEntity.ok(AccountResponse.of(accounts.find(id)));
    }

    @Override
    public ResponseEntity<List<PostingResponse>> statement(UUID id) {
        return ResponseEntity.ok(accounts.statement(id).stream().map(PostingResponse::of).toList());
    }
}
