package com.ibatulanand.discoveryserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "EUREKA_USERNAME=registry-client",
                "EUREKA_PASSWORD=test-only-password",
                "management.tracing.enabled=false"
        })
class EurekaRegistryAuthenticationTest {

    private static final String USERNAME = "registry-client";
    private static final String PASSWORD = "test-only-password";
    private static final String INSTANCE_TEMPLATE = """
            {"instance":{
              "instanceId":"attacker.example:%1$s:443",
              "hostName":"attacker.example",
              "app":"%1$s",
              "ipAddr":"203.0.113.10",
              "status":"UP",
              "port":{"$":443,"@enabled":"true"},
              "dataCenterInfo":{"@class":"com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo","name":"MyOwn"}
            }}
            """;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void anonymousRegistrationIsRejectedAndNotStored() {
        assertThat(restTemplate.postForEntity("/eureka/apps/ORDER-SERVICE", instance("ORDER-SERVICE"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(restTemplate.withBasicAuth(USERNAME, PASSWORD)
                .getForEntity("/eureka/apps/ORDER-SERVICE", String.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void anonymousRegistryReadAndDeregistrationAreRejected() {
        assertThat(restTemplate.getForEntity("/eureka/apps", String.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(restTemplate.exchange("/eureka/apps/ORDER-SERVICE/attacker.example:ORDER-SERVICE:443",
                HttpMethod.DELETE, null, String.class).getStatusCode())
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThat(restTemplate.withBasicAuth(USERNAME, "wrong")
                .postForEntity("/eureka/apps/ORDER-SERVICE", instance("ORDER-SERVICE"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void clientWithCredentialsCanRegister() {
        TestRestTemplate client = restTemplate.withBasicAuth(USERNAME, PASSWORD);

        assertThat(client.postForEntity("/eureka/apps/INVENTORY-SERVICE", instance("INVENTORY-SERVICE"), String.class)
                .getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(client.getForEntity("/eureka/apps/INVENTORY-SERVICE", String.class).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    private static HttpEntity<String> instance(String app) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(INSTANCE_TEMPLATE.formatted(app), headers);
    }
}
