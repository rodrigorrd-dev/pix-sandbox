package br.com.pixmanager.ledger.infrastructure.persistence.adapter;

import br.com.pixmanager.ledger.core.domain.entity.Posting;
import br.com.pixmanager.ledger.core.port.out.persistence.PostingPersistencePortOut;
import br.com.pixmanager.ledger.infrastructure.persistence.adapter.mapper.LedgerEntityMapper;
import br.com.pixmanager.ledger.infrastructure.persistence.repository.PostingRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
public class PostingPersistenceAdapter implements PostingPersistencePortOut {

    private final PostingRepository repository;

    public PostingPersistenceAdapter(PostingRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean insertIfAbsent(Posting p) {
        return repository.insertIfAbsent(p.accountId(), p.amount(), p.direction().name(), p.reference(), p.createdAt()) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Posting> findLatestByAccount(UUID accountId) {
        return repository.findTop100ByAccountIdOrderByIdDesc(accountId).stream().map(LedgerEntityMapper::toDomain).toList();
    }
}
