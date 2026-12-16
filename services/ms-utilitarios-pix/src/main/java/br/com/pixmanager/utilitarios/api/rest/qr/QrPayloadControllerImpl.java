package br.com.pixmanager.utilitarios.api.rest.qr;

import br.com.pixmanager.utilitarios.core.port.in.qr.QrPayloadUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QrPayloadControllerImpl implements QrPayloadController {

    private final QrPayloadUseCase payloads;

    public QrPayloadControllerImpl(QrPayloadUseCase payloads) {
        this.payloads = payloads;
    }

    @Override
    public ResponseEntity<String> payload(String name) {
        return ResponseEntity.ok(payloads.payload(name));
    }
}
