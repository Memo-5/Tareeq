package com.tareeq;

import com.tareeq.config.TareeqProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Tareeq educational career guidance and adaptive roadmap backend.
 */
@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(TareeqProperties.class)
public class TareeqApplication {

    public static void main(String[] args) {
        SpringApplication.run(TareeqApplication.class, args);
    }
}
