package com.ensa.agile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AgileProjectManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgileProjectManagerApplication.class, args);
    }
}