package com.lcs.findraco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.lcs.findraco", "com.lcs.daruma"})
@ConfigurationPropertiesScan(basePackages = {"com.lcs.findraco", "com.lcs.daruma"})
@EnableScheduling
public class FindracoApplication {

    public static void main(String[] args) {
        SpringApplication.run(FindracoApplication.class, args);
    }
}
