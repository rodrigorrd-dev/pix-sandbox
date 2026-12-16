package br.com.pixmanager.ledger.core.port.out.persistence;

import br.com.pixmanager.ledger.core.domain.entity.Reservation;
import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;

import java.util.Optional;

public interface ReservationPersistencePortOut {

    /** {@code false} quando a chave de idempotência já existe. */
    boolean insertIfAbsent(Reservation reservation);

    Optional<Reservation> findByIdempotencyKey(String idempotencyKey);

    /** Só decide uma reserva ainda {@code RESERVED}. */
    boolean decide(String idempotencyKey, ReservationStatus status);
}
