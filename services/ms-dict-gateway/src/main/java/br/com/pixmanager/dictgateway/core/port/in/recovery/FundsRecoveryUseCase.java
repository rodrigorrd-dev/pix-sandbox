package br.com.pixmanager.dictgateway.core.port.in.recovery;

public interface FundsRecoveryUseCase {

    String open(String endToEndId);

    void cancel(String id);
}
