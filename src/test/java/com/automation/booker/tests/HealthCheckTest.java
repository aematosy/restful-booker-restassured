package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("smoke")
@DisplayName("Health Check - /ping")
class HealthCheckTest extends BaseTest {

    @Test
    @DisplayName("GET /ping retorna 201 Created cuando la API está operativa")
    void shouldReturnCreatedWhenApiIsHealthy() {
        Response response = pingClient.ping();

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.asString()).isEqualTo("Created");
    }
}
