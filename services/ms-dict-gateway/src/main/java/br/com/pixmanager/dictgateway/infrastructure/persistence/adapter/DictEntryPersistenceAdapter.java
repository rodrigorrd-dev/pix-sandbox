package br.com.pixmanager.dictgateway.infrastructure.persistence.adapter;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;
import br.com.pixmanager.dictgateway.core.port.out.persistence.DictEntryPersistencePortOut;
import br.com.pixmanager.dictgateway.infrastructure.persistence.adapter.mapper.DictEntryEntityMapper;
import br.com.pixmanager.dictgateway.infrastructure.persistence.repository.DictEntryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DictEntryPersistenceAdapter implements DictEntryPersistencePortOut {

    private final DictEntryRepository repository;

    public DictEntryPersistenceAdapter(DictEntryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public boolean insertIfAbsent(DictEntry e) {
        return repository.insertIfAbsent(e.key(), e.keyType(), e.cid(), e.ispb(), e.branch(), e.account(), e.accountType(),
                e.ownerDocument(), e.ownerName(), e.registeredAt()) == 1;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DictEntry> findByKey(String key) {
        return repository.findById(key).map(DictEntryEntityMapper::toDomain);
    }

    @Override
    @Transactional
    public void deleteByKey(String key) {
        repository.removeByKey(key);
    }
}
