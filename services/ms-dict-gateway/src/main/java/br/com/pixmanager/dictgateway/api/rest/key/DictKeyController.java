package br.com.pixmanager.dictgateway.api.rest.key;

import br.com.pixmanager.dictgateway.api.rest.key.dto.request.KeyRequest;
import br.com.pixmanager.dictgateway.api.rest.key.dto.request.RegisterKeyRequest;
import br.com.pixmanager.dictgateway.api.rest.key.dto.response.LookupKeyResponse;
import br.com.pixmanager.dictgateway.api.rest.key.dto.response.RegisterKeyResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** Contrato de {@code DictGatewayHttpAdapter} (SPEC 03). */
@RequestMapping("/dict/v1/entries")
@Validated
public interface DictKeyController {

    @PostMapping
    ResponseEntity<RegisterKeyResponse> register(@Valid @RequestBody RegisterKeyRequest request);

    @PostMapping("/deletion")
    ResponseEntity<Void> delete(@Valid @RequestBody KeyRequest request);

    @PostMapping("/lookup")
    ResponseEntity<LookupKeyResponse> lookup(@Valid @RequestBody KeyRequest request);
}
