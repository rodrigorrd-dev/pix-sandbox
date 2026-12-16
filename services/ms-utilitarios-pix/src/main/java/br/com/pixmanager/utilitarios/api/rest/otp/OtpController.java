package br.com.pixmanager.utilitarios.api.rest.otp;

import br.com.pixmanager.utilitarios.api.rest.otp.dto.request.OtpRequest;
import br.com.pixmanager.utilitarios.api.rest.otp.dto.response.OtpResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Contrato de {@code HttpOtpSenderAdapter}, mais a leitura do último código (SÓ dev). */
@RequestMapping("/otp/v1")
@Validated
public interface OtpController {

    @PostMapping("/messages")
    ResponseEntity<Void> send(@Valid @RequestBody OtpRequest request);

    @GetMapping("/last")
    ResponseEntity<OtpResponse> last(@RequestParam String destination);
}
