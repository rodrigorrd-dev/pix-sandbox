package br.com.pixmanager.dictgateway.api.rest.recovery;

import br.com.pixmanager.dictgateway.api.rest.recovery.dto.request.FundsRecoveryRequest;
import br.com.pixmanager.dictgateway.api.rest.recovery.dto.response.FundsRecoveryResponse;
import br.com.pixmanager.dictgateway.core.port.in.recovery.FundsRecoveryUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FundsRecoveryControllerImpl implements FundsRecoveryController {

    private final FundsRecoveryUseCase recoveries;

    public FundsRecoveryControllerImpl(FundsRecoveryUseCase recoveries) {
        this.recoveries = recoveries;
    }

    @Override
    public ResponseEntity<FundsRecoveryResponse> open(FundsRecoveryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new FundsRecoveryResponse(recoveries.open(request.endToEndId())));
    }

    @Override
    public ResponseEntity<Void> cancel(String id) {
        recoveries.cancel(id);
        return ResponseEntity.ok().build();
    }
}
