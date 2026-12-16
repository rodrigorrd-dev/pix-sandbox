package br.com.pixmanager.dictgateway.infrastructure.persistence.adapter;

import br.com.pixmanager.dictgateway.core.port.out.persistence.FundsRecoveryPersistencePortOut;
import br.com.pixmanager.dictgateway.infrastructure.persistence.entity.FundsRecoveryEntity;
import br.com.pixmanager.dictgateway.infrastructure.persistence.repository.FundsRecoveryRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FundsRecoveryPersistenceAdapter implements FundsRecoveryPersistencePortOut {

    private final FundsRecoveryRepository repository;

    public FundsRecoveryPersistenceAdapter(FundsRecoveryRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void save(String id, String endToEndId) {
        repository.save(new FundsRecoveryEntity(id, endToEndId));
    }

    @Override
    @Transactional
    public void cancel(String id) {
        repository.findById(id).ifPresent(FundsRecoveryEntity::cancel);
    }
}
