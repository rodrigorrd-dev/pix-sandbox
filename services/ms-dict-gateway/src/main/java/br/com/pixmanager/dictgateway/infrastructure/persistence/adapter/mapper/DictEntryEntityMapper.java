package br.com.pixmanager.dictgateway.infrastructure.persistence.adapter.mapper;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;
import br.com.pixmanager.dictgateway.infrastructure.persistence.entity.DictEntryEntity;

public final class DictEntryEntityMapper {

    private DictEntryEntityMapper() {}

    public static DictEntry toDomain(DictEntryEntity e) {
        return new DictEntry(e.getKey(), e.getKeyType(), e.getCid(), e.getIspb(), e.getBranch(), e.getAccountNumber(),
                e.getAccountType(), e.getOwnerDocument(), e.getOwnerName(), e.getRegisteredAt());
    }
}
