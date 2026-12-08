package com.khmerculture.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class KhmerCultureApplication {

    public static void main(String[] args) {
        SpringApplication.run(KhmerCultureApplication.class, args);
    }
}
