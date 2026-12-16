package br.com.pixmanager.utilitarios.core.application.service.mockdata;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;
import br.com.pixmanager.utilitarios.core.port.in.mockdata.LoadMockDataUseCase;
import br.com.pixmanager.utilitarios.core.port.in.mockdata.QueryMockDataUseCase;
import br.com.pixmanager.utilitarios.core.port.out.bank.BankPortOut;
import br.com.pixmanager.utilitarios.shared.constant.ErrorCodes;
import br.com.pixmanager.utilitarios.shared.exception.NotFoundException;

import java.util.List;
import java.util.UUID;

/** BR-UTL-01 e 02. */
public class MockDataService implements LoadMockDataUseCase, QueryMockDataUseCase {

    private final BankPortOut bank;
    private final List<MockAccount> dataset;

    public MockDataService(BankPortOut bank, List<MockAccount> dataset) {
        this.bank = bank;
        this.dataset = dataset;
    }

    @Override
    public void load() {
        dataset.forEach(account -> {
            bank.openAccount(account);
            bank.registerKey(account);
        });
    }

    @Override
    public List<MockAccount> accounts() {
        return dataset;
    }

    @Override
    public MockAccount account(UUID accountId) {
        return dataset.stream().filter(account -> account.accountId().equals(accountId)).findFirst()
                .orElseThrow(() -> new NotFoundException(ErrorCodes.NOT_FOUND, "Conta fictícia desconhecida."));
    }
}
