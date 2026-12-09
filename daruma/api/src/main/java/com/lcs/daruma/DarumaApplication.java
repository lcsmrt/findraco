package com.lcs.daruma;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DarumaApplication {

    public static void main(String[] args) {
        SpringApplication.run(DarumaApplication.class, args);
    }
}
