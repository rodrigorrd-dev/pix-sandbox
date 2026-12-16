package br.com.pixmanager.spigateway.core.port.out.directory;

import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;

import java.util.Optional;
import java.util.UUID;

public interface AccountDirectoryPortOut {

    Optional<HolderAccount> find(UUID accountId);
}
