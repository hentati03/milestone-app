package tn.iit.milestone.config;

import java.time.Clock;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan
public class ApplicationConfig {

    /** Injectée dans les services pour pouvoir figer la date dans les tests. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
