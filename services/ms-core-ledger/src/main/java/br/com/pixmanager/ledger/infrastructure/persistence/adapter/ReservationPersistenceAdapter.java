package br.com.pixmanager.ledger.infrastructure.persistence.adapter;

import br.com.pixmanager.ledger.core.domain.entity.Reservation;
import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;
import br.com.pixmanager.ledger.core.port.out.persistence.ReservationPersistencePortOut;
import br.com.pixmanager.ledger.infrastructure.persistence.adapter.mapper.LedgerEntityMapper;
import br.com.pixmanager.ledger.infrastructure.persistence.repository.ReservationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class ReservationPersistenceAdapter implements ReservationPersistencePortOut {

    private final ReservationRepository repository;

    public ReservationPersistenceAdapter(ReservationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean insertIfAbsent(Reservation r) {
        return repository.insertIfAbsent(r.idempotencyKey(), r.ledgerRef(), r.accountId(), r.amount(), r.purpose(),
                r.status().name()) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> findByIdempotencyKey(String idempotencyKey) {
        return repository.findById(idempotencyKey).map(LedgerEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public boolean decide(String idempotencyKey, ReservationStatus status) {
        return repository.decide(idempotencyKey, status.name()) == 1;
    }
}
