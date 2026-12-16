package br.com.pixmanager.utilitarios.api.rest.otp;

import br.com.pixmanager.utilitarios.api.rest.otp.dto.request.OtpRequest;
import br.com.pixmanager.utilitarios.api.rest.otp.dto.response.OtpResponse;
import br.com.pixmanager.utilitarios.core.domain.entity.OtpMessage;
import br.com.pixmanager.utilitarios.core.port.in.otp.OtpInboxUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OtpControllerImpl implements OtpController {

    private final OtpInboxUseCase inbox;

    public OtpControllerImpl(OtpInboxUseCase inbox) {
        this.inbox = inbox;
    }

    @Override
    public ResponseEntity<Void> send(OtpRequest r) {
        inbox.accept(new OtpMessage(r.channel(), r.destination(), r.code(), r.validForSeconds()));
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @Override
    public ResponseEntity<OtpResponse> last(String destination) {
        OtpMessage m = inbox.last(destination);
        return ResponseEntity.ok(new OtpResponse(m.channel(), m.destination(), m.code(), m.validForSeconds()));
    }
}
