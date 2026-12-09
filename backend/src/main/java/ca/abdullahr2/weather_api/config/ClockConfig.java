package ca.abdullahr2.weather_api.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Provides the current time as a bean instead of calling LocalDate.now() directly,
 * so tests can swap in a fixed clock and get repeatable results.
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
