package br.com.pixmanager.utilitarios.core.port.in.mockdata;

public interface LoadMockDataUseCase {

    /** Abre as contas no core e registra as chaves no DICT. Idempotente. */
    void load();
}
