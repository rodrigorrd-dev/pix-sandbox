package br.com.pixmanager.dictgateway.core.port.in.key;

import br.com.pixmanager.dictgateway.core.domain.entity.DictEntry;

public interface RegisterKeyUseCase {

    DictEntry register(RegisterKeyCommand command);

    record RegisterKeyCommand(String key, String keyType, String ispb, String branch, String account, String accountType,
                              String ownerDocument, String ownerName) {}
}
