package br.com.pixmanager.spigateway.core.application.service.settlement;

import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.core.domain.entity.SettledPix;
import br.com.pixmanager.spigateway.core.port.in.settlement.ReceiveExternalPixUseCase;
import br.com.pixmanager.spigateway.core.port.out.directory.AccountDirectoryPortOut;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;
import br.com.pixmanager.spigateway.shared.constant.ErrorCodes;
import br.com.pixmanager.spigateway.shared.exception.NotFoundException;

import java.time.Clock;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** BR-SPI-08. */
public class ReceiveExternalPixService implements ReceiveExternalPixUseCase {

    /** "Outro banco" fictício (SPEC 04). */
    private static final String EXTERNAL_ISPB = "60746948";

    private final SpiPublisherPortOut publisher;
    private final AccountDirectoryPortOut directory;
    private final String ispb;
    private final Clock clock;

    public ReceiveExternalPixService(SpiPublisherPortOut publisher, AccountDirectoryPortOut directory, String ispb, Clock clock) {
        this.publisher = publisher;
        this.directory = directory;
        this.ispb = ispb;
        this.clock = clock;
    }

    @Override
    public String receive(ReceiveExternalPixCommand command) {
        HolderAccount receiver = directory.find(command.receiverAccountId())
                .orElseThrow(() -> new NotFoundException(ErrorCodes.NOT_FOUND, "Conta desconhecida nos dados simulados."));
        String e2e = "E" + EXTERNAL_ISPB
                + DateTimeFormatter.ofPattern("yyyyMMddHHmm").withZone(ZoneOffset.UTC).format(clock.instant())
                + UUID.randomUUID().toString().replace("-", "").substring(0, 11);
        HolderAccount payer = new HolderAccount(null, command.payerName() == null ? "Maria Beneficiária" : command.payerName(),
                "CPF", "11144477735", EXTERNAL_ISPB, "0001", "987654", "CACC");
        publisher.paymentSettled(new SettledPix("spi-" + e2e + "-IN", e2e, command.txid(), command.amount(), ispb,
                receiver.branch(), receiver.number(), receiver.type(), payer));
        return e2e;
    }
}
