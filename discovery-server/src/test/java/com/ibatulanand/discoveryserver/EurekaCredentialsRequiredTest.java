package com.ibatulanand.discoveryserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.env.StandardEnvironment;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EurekaCredentialsRequiredTest {

    private static SpringApplicationBuilder discoveryServerIgnoringHostEnvironment() {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        return new SpringApplicationBuilder(DiscoveryServerApplication.class).environment(environment);
    }

    @Test
    void startupFailsWithoutRegistryCredentials() {
        assertThatThrownBy(() -> discoveryServerIgnoringHostEnvironment()
                .properties("server.port=0", "management.tracing.enabled=false")
                .run().close())
                .hasStackTraceContaining("Could not resolve placeholder 'EUREKA_USERNAME'");
    }

    @Test
    void startupFailsWithBlankPassword() {
        assertThatThrownBy(() -> discoveryServerIgnoringHostEnvironment()
                .properties("server.port=0", "management.tracing.enabled=false",
                        "EUREKA_USERNAME=registry-client", "EUREKA_PASSWORD=")
                .run().close())
                .hasStackTraceContaining("EUREKA_PASSWORD must be set");
    }
}
