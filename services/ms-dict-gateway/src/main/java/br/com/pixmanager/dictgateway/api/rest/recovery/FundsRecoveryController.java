package br.com.pixmanager.dictgateway.api.rest.recovery;

import br.com.pixmanager.dictgateway.api.rest.recovery.dto.request.FundsRecoveryRequest;
import br.com.pixmanager.dictgateway.api.rest.recovery.dto.response.FundsRecoveryResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** Contrato de {@code MedGatewayHttpAdapter}. */
@RequestMapping("/dict/v1/funds-recoveries")
@Validated
public interface FundsRecoveryController {

    @PostMapping
    ResponseEntity<FundsRecoveryResponse> open(@Valid @RequestBody FundsRecoveryRequest request);

    @PostMapping("/{id}/cancellation")
    ResponseEntity<Void> cancel(@PathVariable String id);
}
