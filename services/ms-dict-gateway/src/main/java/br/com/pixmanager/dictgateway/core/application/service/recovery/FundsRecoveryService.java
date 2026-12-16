package br.com.pixmanager.dictgateway.core.application.service.recovery;

import br.com.pixmanager.dictgateway.core.port.in.recovery.FundsRecoveryUseCase;
import br.com.pixmanager.dictgateway.core.port.out.persistence.FundsRecoveryPersistencePortOut;

import java.util.UUID;

/** BR-DICT-07. */
public class FundsRecoveryService implements FundsRecoveryUseCase {

    private final FundsRecoveryPersistencePortOut recoveries;

    public FundsRecoveryService(FundsRecoveryPersistencePortOut recoveries) {
        this.recoveries = recoveries;
    }

    @Override
    public String open(String endToEndId) {
        String id = "FR-" + UUID.randomUUID();
        recoveries.save(id, endToEndId);
        return id;
    }

    @Override
    public void cancel(String id) {
        recoveries.cancel(id);
    }
}
