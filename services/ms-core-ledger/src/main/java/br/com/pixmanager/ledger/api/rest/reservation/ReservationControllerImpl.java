package br.com.pixmanager.ledger.api.rest.reservation;

import br.com.pixmanager.ledger.api.rest.reservation.dto.request.ReserveRequest;
import br.com.pixmanager.ledger.api.rest.reservation.dto.response.ReservationResponse;
import br.com.pixmanager.ledger.core.port.in.reservation.DecideReservationUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase.ReserveFundsCommand;
import br.com.pixmanager.ledger.shared.constant.ErrorCodes;
import br.com.pixmanager.ledger.shared.exception.BusinessException;
import br.com.pixmanager.ledger.shared.exception.DependencyUnavailableException;
import br.com.pixmanager.ledger.shared.properties.LedgerProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReservationControllerImpl implements ReservationController {

    private final ReserveFundsUseCase reserveFunds;
    private final DecideReservationUseCase decide;
    private final LedgerProperties properties;

    public ReservationControllerImpl(ReserveFundsUseCase reserveFunds, DecideReservationUseCase decide,
                                     LedgerProperties properties) {
        this.reserveFunds = reserveFunds;
        this.decide = decide;
        this.properties = properties;
    }

    @Override
    public ResponseEntity<ReservationResponse> reserve(ReserveRequest request) {
        if (properties.simulations()) {
            simulate(request);
        }
        return ok(reserveFunds.reserve(new ReserveFundsCommand(request.idempotencyKey(), request.accountId(),
                request.amount(), request.purpose())));
    }

    @Override
    public ResponseEntity<ReservationResponse> confirm(String key) {
        return ok(decide.confirm(key));
    }

    @Override
    public ResponseEntity<ReservationResponse> cancel(String key) {
        return ok(decide.cancel(key));
    }

    /** BR-LDG-07: gatilhos de desenvolvimento. */
    private static void simulate(ReserveRequest request) {
        switch (request.amount().toPlainString()) {
            case "99.99" -> throw new BusinessException(ErrorCodes.INSUFFICIENT_FUNDS, "Saldo insuficiente (simulado).");
            case "66.66" -> throw new BusinessException(ErrorCodes.ACCOUNT_BLOCKED, "Conta bloqueada (simulado).");
            case "50.50" -> throw new DependencyUnavailableException("core indisponível (simulado)", null);
            default -> { /* fluxo normal */ }
        }
    }

    private static ResponseEntity<ReservationResponse> ok(String ledgerRef) {
        return ResponseEntity.ok(new ReservationResponse(ledgerRef));
    }
}
