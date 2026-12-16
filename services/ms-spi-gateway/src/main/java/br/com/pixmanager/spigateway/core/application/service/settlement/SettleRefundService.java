package br.com.pixmanager.spigateway.core.application.service.settlement;

import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettleRefundUseCase;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;

/** BR-SPI-05 a 07. */
public class SettleRefundService implements SettleRefundUseCase {

    private final SpiPublisherPortOut publisher;
    private final AutoSettlement automatic;

    public SettleRefundService(SpiPublisherPortOut publisher, AutoSettlement automatic) {
        this.publisher = publisher;
        this.automatic = automatic;
    }

    @Override
    public void settle(String rtrId, String endToEndId) {
        if (automatic.enabled()) {
            publisher.refundStatus("spi-" + rtrId + "-SETTLED", rtrId, endToEndId, SettlementStatus.SETTLED);
        }
    }
}
