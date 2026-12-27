package com.automation.booker.config;

import com.automation.booker.report.ExtentRestAssuredFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class SpecFactory {

    private SpecFactory() {}

    public static RequestSpecification baseRequestSpec() {
        int timeout = ConfigManager.getTimeoutMs();

        RestAssuredConfig config = RestAssuredConfig.newConfig()
                .encoderConfig(EncoderConfig.encoderConfig()
                        .appendDefaultContentCharsetToContentTypeIfUndefined(false))
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeout)
                        .setParam("http.socket.timeout", timeout)
                        .setParam("http.connection-manager.timeout", (long) timeout));

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Accept", "application/json")
                .setConfig(config)
                .addFilter(new ExtentRestAssuredFilter());

        if (ConfigManager.isRelaxedHttps()) {
            builder.setRelaxedHTTPSValidation();
        }

        return builder.build();
    }
}
