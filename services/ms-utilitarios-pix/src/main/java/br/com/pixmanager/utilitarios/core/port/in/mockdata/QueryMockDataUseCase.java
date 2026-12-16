package br.com.pixmanager.utilitarios.core.port.in.mockdata;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;

import java.util.List;
import java.util.UUID;

public interface QueryMockDataUseCase {

    List<MockAccount> accounts();

    MockAccount account(UUID accountId);
}
