package br.com.pixmanager.spigateway.core.application.service.settlement;

import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.port.in.settlement.ConfigureSettlementUseCase;

public class ConfigureSettlementService implements ConfigureSettlementUseCase {

    private final AutoSettlement automatic;

    public ConfigureSettlementService(AutoSettlement automatic) {
        this.automatic = automatic;
    }

    @Override
    public void autoSettle(boolean enabled) {
        automatic.change(enabled);
    }
}
