package br.com.pixmanager.spigateway.api.rest.simulation;

import br.com.pixmanager.spigateway.api.rest.simulation.dto.request.AutoSettleRequest;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.request.IncomingPixRequest;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.response.AutoSettleResponse;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.response.IncomingPixResponse;
import br.com.pixmanager.spigateway.core.port.in.settlement.ConfigureSettlementUseCase;
import br.com.pixmanager.spigateway.core.port.in.settlement.ReceiveExternalPixUseCase;
import br.com.pixmanager.spigateway.core.port.in.settlement.ReceiveExternalPixUseCase.ReceiveExternalPixCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SimulationControllerImpl implements SimulationController {

    private final ReceiveExternalPixUseCase receivePix;
    private final ConfigureSettlementUseCase settlement;

    public SimulationControllerImpl(ReceiveExternalPixUseCase receivePix, ConfigureSettlementUseCase settlement) {
        this.receivePix = receivePix;
        this.settlement = settlement;
    }

    @Override
    public ResponseEntity<IncomingPixResponse> incomingPix(IncomingPixRequest r) {
        String endToEndId = receivePix.receive(new ReceiveExternalPixCommand(r.accountId(), r.amount().setScale(2), r.txid(),
                r.payerName()));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new IncomingPixResponse(endToEndId));
    }

    @Override
    public ResponseEntity<AutoSettleResponse> autoSettle(AutoSettleRequest request) {
        settlement.autoSettle(request.enabled());
        return ResponseEntity.ok(new AutoSettleResponse(request.enabled()));
    }
}
