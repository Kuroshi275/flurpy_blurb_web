package com.flurpyblurb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FlurpyApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlurpyApplication.class, args);
    }
}
