package br.com.pixmanager.dictgateway.core.port.in.key;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;

public interface LookupKeyUseCase {

    DictEntry lookup(String keyType, String key);
}
