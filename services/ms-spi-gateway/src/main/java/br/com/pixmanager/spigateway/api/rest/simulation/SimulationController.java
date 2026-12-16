package br.com.pixmanager.spigateway.api.rest.simulation;

import br.com.pixmanager.spigateway.api.rest.simulation.dto.request.AutoSettleRequest;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.request.IncomingPixRequest;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.response.AutoSettleResponse;
import br.com.pixmanager.spigateway.api.rest.simulation.dto.response.IncomingPixResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/spi/v1/simulations")
@Validated
public interface SimulationController {

    @PostMapping("/incoming-pix")
    ResponseEntity<IncomingPixResponse> incomingPix(@Valid @RequestBody IncomingPixRequest request);

    @PutMapping("/auto-settle")
    ResponseEntity<AutoSettleResponse> autoSettle(@RequestBody AutoSettleRequest request);
}
