package br.com.pixmanager.spigateway.core.port.in.settlement;

import br.com.pixmanager.spigateway.core.domain.entity.PaymentInstruction;

public interface SettlePaymentUseCase {

    void settle(PaymentInstruction instruction);
}
