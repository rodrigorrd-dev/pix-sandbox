package br.com.pixmanager.spigateway.core.application.service.settlement;

import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.domain.entity.PaymentInstruction;
import br.com.pixmanager.spigateway.core.domain.entity.SettledPix;
import br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus;
import br.com.pixmanager.spigateway.core.port.in.settlement.SettlePaymentUseCase;
import br.com.pixmanager.spigateway.core.port.out.directory.AccountDirectoryPortOut;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;

import java.math.BigDecimal;

/** BR-SPI-01..04 e 06. O {@code messageId} determinístico torna a reentrega inofensiva. */
public class SettlePaymentService implements SettlePaymentUseCase {

    /** BR-SPI-04: valor que simula a rejeição do SPI. */
    private static final BigDecimal REJECTION_TRIGGER = new BigDecimal("88.88");

    private final SpiPublisherPortOut publisher;
    private final AccountDirectoryPortOut directory;
    private final AutoSettlement automatic;
    private final String ispb;

    public SettlePaymentService(SpiPublisherPortOut publisher, AccountDirectoryPortOut directory, AutoSettlement automatic,
                                String ispb) {
        this.publisher = publisher;
        this.directory = directory;
        this.automatic = automatic;
        this.ispb = ispb;
    }

    @Override
    public void settle(PaymentInstruction p) {
        if (!automatic.enabled()) {
            return;
        }
        String e2e = p.endToEndId();
        publisher.paymentStatus("spi-" + e2e + "-SENT", e2e, SettlementStatus.SENT, null);
        if (p.amount().compareTo(REJECTION_TRIGGER) == 0) {
            publisher.paymentStatus("spi-" + e2e + "-REJECTED", e2e, SettlementStatus.REJECTED, "AC03");
            return;
        }
        publisher.paymentStatus("spi-" + e2e + "-SETTLED", e2e, SettlementStatus.SETTLED, null);
        if (ispb.equals(p.destinationIspb())) {
            publisher.paymentSettled(new SettledPix("spi-" + e2e + "-IN", e2e, p.txid(), p.amount(), ispb, p.destinationBranch(),
                    p.destinationAccount(), p.destinationAccountType(), directory.find(p.payerAccountId()).orElse(null)));
        }
    }
}
