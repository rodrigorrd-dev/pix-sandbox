package br.com.pixmanager.spigateway.infrastructure;

import br.com.pixmanager.spigateway.core.domain.entity.HolderAccount;
import br.com.pixmanager.spigateway.core.port.out.directory.AccountDirectoryPortOut;
import br.com.pixmanager.spigateway.core.port.out.event.SpiPublisherPortOut;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"spring.kafka.listener.auto-startup=false", "pix.institution.ispb=12345678"})
@AutoConfigureMockMvc
class SimulationApiIT {

    @Autowired MockMvc mvc;
    @MockitoBean AccountDirectoryPortOut directory;
    @MockitoBean SpiPublisherPortOut publisher;

    @Test
    @DisplayName("BR-SPI-08 incoming-pix responde 202 com endToEndId e publica o recebimento; conta desconhecida é 404")
    void incomingPix() throws Exception {
        UUID id = UUID.randomUUID();
        when(directory.find(id)).thenReturn(Optional.of(
                new HolderAccount(id, "Teste", "CPF", "39053344705", "12345678", "0001", "100002", "CACC")));
        String body = "{\"accountId\":\"%s\",\"amount\":10}";

        mvc.perform(post("/spi/v1/simulations/incoming-pix").contentType(MediaType.APPLICATION_JSON).content(body.formatted(id)))
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.endToEndId").isNotEmpty());
        verify(publisher).paymentSettled(any());

        mvc.perform(post("/spi/v1/simulations/incoming-pix").contentType(MediaType.APPLICATION_JSON)
                .content(body.formatted(UUID.randomUUID()))).andExpect(status().isNotFound());
        mvc.perform(post("/spi/v1/simulations/incoming-pix").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("BR-SPI-07 auto-settle é ligado e desligado pela API")
    void autoSettle() throws Exception {
        for (boolean enabled : new boolean[]{false, true}) {
            mvc.perform(put("/spi/v1/simulations/auto-settle").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"enabled\":" + enabled + "}")).andExpect(status().isOk()).andExpect(jsonPath("$.enabled").value(enabled));
        }
    }

    @Test
    @DisplayName("BR-SPI-08 o contrato de Pix Automático aceita a decisão")
    void automaticAuthorization() throws Exception {
        for (String action : new String[]{"approval", "rejection", "cancellation"}) {
            mvc.perform(post("/spi/v1/automatic/authorizations/RR1/" + action)).andExpect(status().isOk());
        }
    }
}
