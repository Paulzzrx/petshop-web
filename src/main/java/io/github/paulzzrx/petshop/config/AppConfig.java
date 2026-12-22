package io.github.paulzzrx.petshop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    /**
     * The current time comes from a Clock bean instead of LocalDateTime.now() directly,
     * so unit tests can use a fixed date.
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
