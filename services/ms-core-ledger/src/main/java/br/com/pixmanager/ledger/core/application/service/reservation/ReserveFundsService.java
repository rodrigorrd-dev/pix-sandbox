package br.com.pixmanager.ledger.core.application.service.reservation;

import br.com.pixmanager.ledger.core.domain.entity.Account;
import br.com.pixmanager.ledger.core.domain.entity.Reservation;
import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;
import br.com.pixmanager.ledger.core.port.in.reservation.ReserveFundsUseCase;
import br.com.pixmanager.ledger.core.port.out.persistence.AccountPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.ReservationPersistencePortOut;
import br.com.pixmanager.ledger.shared.constant.ErrorCodes;
import br.com.pixmanager.ledger.shared.exception.BusinessException;

import java.util.UUID;

/** BR-LDG-01, 02 e 04. Transação em volta do caso de uso: a recusa desfaz a reserva. */
public class ReserveFundsService implements ReserveFundsUseCase {

    private final AccountPersistencePortOut accounts;
    private final ReservationPersistencePortOut reservations;

    public ReserveFundsService(AccountPersistencePortOut accounts, ReservationPersistencePortOut reservations) {
        this.accounts = accounts;
        this.reservations = reservations;
    }

    @Override
    public String reserve(ReserveFundsCommand command) {
        if (command.amount().signum() <= 0) {
            throw new BusinessException(ErrorCodes.INVALID_AMOUNT, "O valor deve ser positivo.");
        }
        Account account = accounts.findById(command.accountId())
                .orElseThrow(() -> new BusinessException(ErrorCodes.ACCOUNT_NOT_FOUND, "Conta não encontrada no core."));
        Reservation reservation = new Reservation(command.idempotencyKey(), "led-" + UUID.randomUUID(), command.accountId(),
                command.amount(), command.purpose(), ReservationStatus.RESERVED);
        if (!reservations.insertIfAbsent(reservation)) {
            return reservations.findByIdempotencyKey(command.idempotencyKey()).orElseThrow().ledgerRef();
        }
        if (!account.active()) {
            throw new BusinessException(ErrorCodes.ACCOUNT_BLOCKED, "Conta bloqueada.");
        }
        if (!accounts.hold(command.accountId(), command.amount())) {
            throw new BusinessException(ErrorCodes.INSUFFICIENT_FUNDS, "Saldo insuficiente.");
        }
        return reservation.ledgerRef();
    }
}
