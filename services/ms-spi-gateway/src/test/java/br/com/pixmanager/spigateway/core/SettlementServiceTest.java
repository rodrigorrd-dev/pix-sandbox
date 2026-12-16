package br.com.pixmanager.spigateway.core;

import br.com.pixmanager.spigateway.core.application.service.settlement.ConfigureSettlementService;
import br.com.pixmanager.spigateway.core.application.service.settlement.ReceiveExternalPixService;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettlePaymentService;
import br.com.pixmanager.spigateway.core.application.service.settlement.SettleRefundService;
import br.com.pixmanager.spigateway.core.domain.entity.AutoSettlement;
import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.core.domain.entity.PaymentInstruction;
import br.com.pixmanager.spigateway.core.domain.entity.SettledPix;
import br.com.pixmanager.spigateway.core.domain.enums.SettlementStatus;
import br.com.pixmanager.spigateway.core.port.in.settlement.ReceiveExternalPixUseCase.ReceiveExternalPixCommand;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;
import br.com.pixmanager.spigateway.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SettlementServiceTest {

    private final List<String> published = new ArrayList<>();
    private final SpiPublisherPortOut publisher = new SpiPublisherPortOut() {
        public void paymentStatus(String id, String e2e, SettlementStatus status, String reason) { published.add(status.name()); }
        public void paymentSettled(SettledPix pix) { published.add("IN:" + pix.receiverAccount()); }
        public void refundStatus(String id, String rtr, String e2e, SettlementStatus status) { published.add("REFUND:" + status); }
    };
    private final AutoSettlement automatic = new AutoSettlement(true);
    private final SettlePaymentService payments = new SettlePaymentService(publisher, id -> Optional.empty(), automatic, "12345678");
    private final SettleRefundService refunds = new SettleRefundService(publisher, automatic);

    private static PaymentInstruction to(String ispb, String amount) {
        return new PaymentInstruction("E1", UUID.randomUUID(), new BigDecimal(amount), ispb, "0001", "100002", "CACC", null);
    }

    @Test
    @DisplayName("BR-SPI-02 Pix entre contas da casa gera o recebimento")
    void internalTransfer() {
        payments.settle(to("12345678", "50.00"));
        assertThat(published).containsExactly("SENT", "SETTLED", "IN:100002");
    }

    @Test
    @DisplayName("BR-SPI-03 destino de outro banco só devolve status")
    void externalTransfer() {
        payments.settle(to("60746948", "50.00"));
        assertThat(published).containsExactly("SENT", "SETTLED");
    }

    @Test
    @DisplayName("BR-SPI-04 88.88 é rejeitado")
    void rejection() {
        payments.settle(to("12345678", "88.88"));
        assertThat(published).containsExactly("SENT", "REJECTED");
    }

    @Test
    @DisplayName("BR-SPI-05 devolução reservada é liquidada")
    void refund() {
        refunds.settle("D1", "E1");
        assertThat(published).containsExactly("REFUND:SETTLED");
    }

    @Test
    @DisplayName("BR-SPI-07 liquidação automática desligada não publica nada")
    void manualMode() {
        new ConfigureSettlementService(automatic).autoSettle(false);
        payments.settle(to("12345678", "50.00"));
        refunds.settle("D1", "E1");
        assertThat(published).isEmpty();
    }

    @Test
    @DisplayName("BR-SPI-08 Pix de outro banco chega à conta conhecida")
    void incomingFromOutside() {
        UUID id = UUID.randomUUID();
        HolderAccount holder = new HolderAccount(id, "Teste", "CPF", "39053344705", "12345678", "0001", "100002", "CACC");
        var service = new ReceiveExternalPixService(publisher, requested -> requested.equals(id) ? Optional.of(holder) : Optional.empty(),
                "12345678", Clock.systemUTC());

        String e2e = service.receive(new ReceiveExternalPixCommand(id, new BigDecimal("10.00"), null, null));

        assertThat(e2e).startsWith("E60746948").hasSize(32);
        assertThat(published).containsExactly("IN:100002");
        var unknown = new ReceiveExternalPixCommand(UUID.randomUUID(), BigDecimal.ONE, null, null);
        assertThatThrownBy(() -> service.receive(unknown)).isInstanceOf(NotFoundException.class);
    }
}
