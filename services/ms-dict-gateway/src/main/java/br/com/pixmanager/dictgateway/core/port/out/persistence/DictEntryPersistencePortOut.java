package br.com.pixmanager.dictgateway.core.port.out.persistence;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;

import java.util.Optional;

public interface DictEntryPersistencePortOut {

    /** {@code false} quando a chave já existe. */
    boolean insertIfAbsent(DictEntry entry);

    Optional<DictEntry> findByKey(String key);

    void deleteByKey(String key);
}
