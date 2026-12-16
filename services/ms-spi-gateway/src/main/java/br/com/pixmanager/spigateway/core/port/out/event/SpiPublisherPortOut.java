package br.com.pixmanager.spigateway.core.port.out.event;

import br.com.pixmanager.spigateway.core.domain.entity.SettledPix;
import br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus;

public interface SpiPublisherPortOut {

    void paymentStatus(String messageId, String endToEndId, SettlementStatus status, String reasonCode);

    void paymentSettled(SettledPix pix);

    void refundStatus(String messageId, String rtrId, String endToEndId, SettlementStatus status);
}
