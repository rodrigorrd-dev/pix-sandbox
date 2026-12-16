package br.com.pixmanager.spigateway.api.rest.automatic;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/** Pix Automático (contrato rascunho do ms): o SPI só acusa o recebimento. */
@RequestMapping("/spi/v1/automatic/authorizations")
public interface AutomaticAuthorizationController {

    @PostMapping("/{idRec}/{action:approval|rejection|cancellation}")
    ResponseEntity<Void> decide(@PathVariable String idRec, @PathVariable String action);
}
