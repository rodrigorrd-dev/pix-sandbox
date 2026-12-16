package br.com.pixmanager.utilitarios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class UtilitariosApplication {

    public static void main(String[] args) {
        SpringApplication.run(UtilitariosApplication.class, args);
    }
}
