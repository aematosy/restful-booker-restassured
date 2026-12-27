package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import com.automation.booker.config.ConfigManager;
import com.automation.booker.models.AuthRequest;
import com.automation.booker.models.AuthResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Authentication - /auth")
class AuthTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("POST /auth con credenciales válidas genera un token")
    void shouldGenerateTokenWithValidCredentials() {
        AuthRequest request = new AuthRequest(
                ConfigManager.getAuthUsername(),
                ConfigManager.getAuthPassword()
        );

        Response response = authClient.createToken(request);
        AuthResponse auth = response.as(AuthResponse.class);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(auth.token()).isNotBlank();
        assertThat(auth.reason()).isNull();
    }

    @Test
    @Tag("negative")
    @DisplayName("POST /auth con credenciales inválidas retorna Bad credentials")
    void shouldRejectInvalidCredentials() {
        AuthRequest request = new AuthRequest("invalid_user", "wrong_pass");

        Response response = authClient.createToken(request);
        AuthResponse auth = response.as(AuthResponse.class);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(auth.token()).isNull();
        assertThat(auth.reason()).isEqualTo("Bad credentials");
    }
}
