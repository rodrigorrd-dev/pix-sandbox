package br.com.pixmanager.spigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SpiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpiGatewayApplication.class, args);
    }
}
