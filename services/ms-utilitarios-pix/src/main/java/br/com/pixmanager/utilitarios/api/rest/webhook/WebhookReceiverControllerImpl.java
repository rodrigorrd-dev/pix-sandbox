package br.com.pixmanager.utilitarios.api.rest.webhook;

import br.com.pixmanager.utilitarios.api.rest.webhook.dto.response.WebhookDeliveryResponse;
import br.com.pixmanager.utilitarios.core.domain.entity.WebhookDelivery;
import br.com.pixmanager.utilitarios.core.port.in.webhook.WebhookReceiverUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookReceiverControllerImpl implements WebhookReceiverController {

    private final WebhookReceiverUseCase receiver;
    private final ObjectMapper mapper;

    public WebhookReceiverControllerImpl(WebhookReceiverUseCase receiver, ObjectMapper mapper) {
        this.receiver = receiver;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Void> receive(String mode, String body, String timestamp, String signature) {
        receiver.receive(mode, timestamp, signature, body);
        return ResponseEntity.status("fail".equals(mode) ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.OK).build();
    }

    @Override
    public ResponseEntity<WebhookDeliveryResponse> last() {
        WebhookDelivery delivery = receiver.last();
        try {
            return ResponseEntity.ok(new WebhookDeliveryResponse(delivery.mode(), delivery.signatureValid(),
                    delivery.timestampFresh(), mapper.readTree(delivery.body())));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Corpo do webhook não é JSON", exception);
        }
    }
}
