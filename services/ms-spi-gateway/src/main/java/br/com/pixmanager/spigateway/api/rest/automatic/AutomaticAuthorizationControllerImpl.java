package br.com.pixmanager.spigateway.api.rest.automatic;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AutomaticAuthorizationControllerImpl implements AutomaticAuthorizationController {

    private static final Logger log = LoggerFactory.getLogger(AutomaticAuthorizationControllerImpl.class);

    @Override
    public ResponseEntity<Void> decide(String idRec, String action) {
        log.info("Pix Automático idRec={} ação={}", idRec, action);
        return ResponseEntity.ok().build();
    }
}
