package br.com.pixmanager.utilitarios.api.rest.mockdata;

import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.request.BrCodeRequest;
import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.response.BrCodeResponse;
import br.com.pixmanager.utilitarios.api.rest.mockdata.dto.response.MockAccountResponse;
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

@RequestMapping("/mock/v1")
@Validated
public interface MockDataController {

    @GetMapping("/accounts")
    ResponseEntity<List<MockAccountResponse>> accounts();

    @GetMapping("/accounts/{id}")
    ResponseEntity<MockAccountResponse> account(@PathVariable UUID id);

    @PostMapping("/br-codes")
    ResponseEntity<BrCodeResponse> brCode(@Valid @RequestBody BrCodeRequest request);
}
