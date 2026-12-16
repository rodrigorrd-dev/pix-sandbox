package br.com.pixmanager.utilitarios.core.port.out.bank;

import br.com.pixmanager.utilitarios.core.domain.entity.MockAccount;

public interface BankPortOut {

    void openAccount(MockAccount account);

    void registerKey(MockAccount account);
}
