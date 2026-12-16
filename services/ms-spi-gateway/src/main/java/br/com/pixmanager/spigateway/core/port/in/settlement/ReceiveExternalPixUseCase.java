package br.com.pixmanager.spigateway.core.port.in.settlement;

import java.math.BigDecimal;
import java.util.UUID;

public interface ReceiveExternalPixUseCase {

    /** Pix vindo de outro banco. @return endToEndId */
    String receive(ReceiveExternalPixCommand command);

    record ReceiveExternalPixCommand(UUID receiverAccountId, BigDecimal amount, String txid, String payerName) {}
}
