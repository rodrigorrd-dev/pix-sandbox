package br.com.pixmanager.ledger.core.port.out.persistence;

import br.com.pixmanager.ledger.core.domain.entity.Posting;

import java.util.List;
import java.util.UUID;

public interface PostingPersistencePortOut {

    /** {@code false} quando já há lançamento com a mesma referência e sentido. */
    boolean insertIfAbsent(Posting posting);

    List<Posting> findLatestByAccount(UUID accountId);
}
