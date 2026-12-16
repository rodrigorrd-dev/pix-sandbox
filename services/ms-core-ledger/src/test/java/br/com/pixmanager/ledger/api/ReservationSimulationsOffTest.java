package br.com.pixmanager.ledger.api;

import br.com.pixmanager.ledger.api.rest.reservation.ReservationControllerImpl;
import br.com.pixmanager.ledger.api.rest.reservation.dto.request.ReserveRequest;
import br.com.pixmanager.ledger.shared.properties.LedgerProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationSimulationsOffTest {

    @Test
    @DisplayName("BR-LDG-07 com LEDGER_SIMULATIONS=false os valores gatilho seguem o fluxo normal")
    void triggersDisabled() {
        var controller = new ReservationControllerImpl(command -> "led-1", null, new LedgerProperties(false));

        var response = controller.reserve(new ReserveRequest("k", UUID.randomUUID(), new BigDecimal("99.99"), "PAYMENT"));

        assertThat(response.getBody().ledgerRef()).isEqualTo("led-1");
    }
}
