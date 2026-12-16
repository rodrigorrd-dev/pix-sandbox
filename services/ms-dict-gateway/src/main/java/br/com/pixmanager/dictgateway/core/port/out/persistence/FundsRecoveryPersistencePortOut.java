package br.com.pixmanager.dictgateway.core.port.out.persistence;

public interface FundsRecoveryPersistencePortOut {

    void save(String id, String endToEndId);

    void cancel(String id);
}
