package com.zhang.energyagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EnergyAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnergyAgentApplication.class, args);
    }
}
