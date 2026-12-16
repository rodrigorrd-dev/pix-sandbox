package br.com.pixmanager.utilitarios.api.rest.webhook;

import br.com.pixmanager.utilitarios.api.rest.webhook.dto.response.WebhookDeliveryResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/webhook-receiver")
public interface WebhookReceiverController {

    @PostMapping("/{mode:ok|fail}/pix")
    ResponseEntity<Void> receive(@PathVariable String mode, @RequestBody String body,
                                 @RequestHeader(name = "x-pix-timestamp", defaultValue = "") String timestamp,
                                 @RequestHeader(name = "x-pix-signature", defaultValue = "") String signature);

    @GetMapping("/last")
    ResponseEntity<WebhookDeliveryResponse> last();
}
