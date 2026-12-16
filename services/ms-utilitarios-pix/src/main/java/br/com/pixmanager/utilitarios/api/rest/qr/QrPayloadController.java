package br.com.pixmanager.utilitarios.api.rest.qr;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/qr/v2")
public interface QrPayloadController {

    @GetMapping(value = "/{name}", produces = "application/jose")
    ResponseEntity<String> payload(@PathVariable String name);
}
