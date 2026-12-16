package br.com.pixmanager.utilitarios.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Simulador NUNCA sobe em hml/prd: lá existe o sistema real. */
@Configuration
@Profile({"hml", "prd"})
public class SimulatorGuard {

    public SimulatorGuard() {
        throw new IllegalStateException("ms-utilitarios-pix é um simulador de desenvolvimento e não pode rodar em hml/prd");
    }
}
