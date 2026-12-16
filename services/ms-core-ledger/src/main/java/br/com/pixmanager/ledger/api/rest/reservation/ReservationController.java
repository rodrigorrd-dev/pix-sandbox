package br.com.pixmanager.ledger.api.rest.reservation;

import br.com.pixmanager.ledger.api.rest.reservation.dto.request.ReserveRequest;
import br.com.pixmanager.ledger.api.rest.reservation.dto.response.ReservationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/** Contrato de {@code CoreLedgerHttpAdapter} (SPEC 02). Comportamento em {@link ReservationControllerImpl}. */
@RequestMapping("/ledger/v1/reservations")
@Validated
public interface ReservationController {

    @PostMapping
    ResponseEntity<ReservationResponse> reserve(@Valid @RequestBody ReserveRequest request);

    @PostMapping("/{key}/confirmation")
    ResponseEntity<ReservationResponse> confirm(@PathVariable String key);

    @PostMapping("/{key}/cancellation")
    ResponseEntity<ReservationResponse> cancel(@PathVariable String key);
}
