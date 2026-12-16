package br.com.pixmanager.ledger.api.rest.account;

import br.com.pixmanager.ledger.api.rest.account.dto.request.OpenAccountRequest;
import br.com.pixmanager.ledger.api.rest.account.dto.response.AccountResponse;
import br.com.pixmanager.ledger.api.rest.account.dto.response.PostingResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RequestMapping("/ledger/v1/accounts")
@Validated
public interface AccountController {

    @PostMapping
    ResponseEntity<AccountResponse> open(@Valid @RequestBody OpenAccountRequest request);

    @GetMapping("/{id}")
    ResponseEntity<AccountResponse> get(@PathVariable UUID id);

    @GetMapping("/{id}/statement")
    ResponseEntity<List<PostingResponse>> statement(@PathVariable UUID id);
}
