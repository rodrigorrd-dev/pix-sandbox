package br.com.pixmanager.ledger.core.port.in.reservation;

public interface DecideReservationUseCase {

    String confirm(String idempotencyKey);

    String cancel(String idempotencyKey);
}
