package com.amincars;

import com.amincars.infrastructure.config.AminCarsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableMethodSecurity
@EnableConfigurationProperties(AminCarsProperties.class)
public class AminCarsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AminCarsApplication.class, args);
    }
}
