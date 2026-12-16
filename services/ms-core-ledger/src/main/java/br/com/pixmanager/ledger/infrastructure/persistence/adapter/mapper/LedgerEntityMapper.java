package br.com.pixmanager.ledger.infrastructure.persistence.adapter.mapper;

import br.com.pixmanager.ledger.core.domain.entity.Account;
import br.com.pixmanager.ledger.core.domain.entity.Posting;
import br.com.pixmanager.ledger.core.domain.entity.Reservation;
import br.com.pixmanager.ledger.core.domain.enums.PostingDirection;
import br.com.pixmanager.ledger.core.domain.enums.ReservationStatus;
import br.com.pixmanager.ledger.infrastructure.persistence.entity.AccountEntity;
import br.com.pixmanager.ledger.infrastructure.persistence.entity.PostingEntity;
import br.com.pixmanager.ledger.infrastructure.persistence.entity.ReservationEntity;

public final class LedgerEntityMapper {

    private LedgerEntityMapper() {}

    public static Account toDomain(AccountEntity e) {
        return new Account(e.getId(), e.getHolderName(), e.getBalance(), e.getHeld(), e.isActive());
    }

    public static Reservation toDomain(ReservationEntity e) {
        return new Reservation(e.getIdempotencyKey(), e.getLedgerRef(), e.getAccountId(), e.getAmount(), e.getPurpose(),
                ReservationStatus.valueOf(e.getStatus()));
    }

    public static Posting toDomain(PostingEntity e) {
        return new Posting(e.getAccountId(), e.getAmount(), PostingDirection.valueOf(e.getDirection()), e.getReference(),
                e.getCreatedAt());
    }
}
