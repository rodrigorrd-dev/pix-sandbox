package br.com.pixmanager.dictgateway.infrastructure.persistence.repository;

import br.com.pixmanager.dictgateway.infrastructure.persistence.entity.FundsRecoveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FundsRecoveryRepository extends JpaRepository<FundsRecoveryEntity, String> {}
