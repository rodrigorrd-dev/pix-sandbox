package br.com.pixmanager.ledger.core.application.service.reservation;

import br.com.pixmanager.ledger.core.domain.entity.Posting;
import br.com.pixmanager.ledger.core.domain.entity.Reservation;
import br.com.pixmanager.ledger.core.domain.enums.PostingDirection;
import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;
import br.com.pixmanager.ledger.core.port.in.reservation.DecideReservationUseCase;
import br.com.pixmanager.ledger.core.port.out.persistence.AccountPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.PostingPersistencePortOut;
import br.com.pixmanager.ledger.core.port.out.persistence.ReservationPersistencePortOut;
import br.com.pixmanager.ledger.shared.constant.ErrorCodes;
import br.com.pixmanager.ledger.shared.exception.BusinessException;

import java.time.Clock;

/** BR-LDG-03 e 06. */
public class DecideReservationService implements DecideReservationUseCase {

    private final AccountPersistencePortOut accounts;
    private final ReservationPersistencePortOut reservations;
    private final PostingPersistencePortOut postings;
    private final Clock clock;

    public DecideReservationService(AccountPersistencePortOut accounts, ReservationPersistencePortOut reservations,
                                    PostingPersistencePortOut postings, Clock clock) {
        this.accounts = accounts;
        this.reservations = reservations;
        this.postings = postings;
        this.clock = clock;
    }

    @Override
    public String confirm(String idempotencyKey) {
        return decide(idempotencyKey, ReservationStatus.CONFIRMED);
    }

    @Override
    public String cancel(String idempotencyKey) {
        return decide(idempotencyKey, ReservationStatus.CANCELLED);
    }

    private String decide(String key, ReservationStatus target) {
        Reservation reservation = load(key);
        if (!reservations.decide(key, target)) {
            if (load(key).status() == target) {
                return reservation.ledgerRef();
            }
            throw new BusinessException(ErrorCodes.RESERVATION_ALREADY_DECIDED, "A reserva já teve outra decisão.");
        }
        if (target == ReservationStatus.CONFIRMED) {
            accounts.debitHeld(reservation.accountId(), reservation.amount());
            postings.insertIfAbsent(new Posting(reservation.accountId(), reservation.amount(), PostingDirection.DEBIT, key,
                    clock.instant()));
        } else {
            accounts.release(reservation.accountId(), reservation.amount());
        }
        return reservation.ledgerRef();
    }

    private Reservation load(String key) {
        return reservations.findByIdempotencyKey(key)
                .orElseThrow(() -> new BusinessException(ErrorCodes.RESERVATION_NOT_FOUND, "Reserva não encontrada."));
    }
}
