package br.com.pixmanager.dictgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DictGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(DictGatewayApplication.class, args);
    }
}
