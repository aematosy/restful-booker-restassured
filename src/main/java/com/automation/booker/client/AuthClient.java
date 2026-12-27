package com.automation.booker.client;

import com.automation.booker.config.SpecFactory;
import com.automation.booker.models.AuthRequest;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AuthClient {

    private static final String AUTH_PATH = "/auth";

    public Response createToken(AuthRequest request) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .body(request)
                .when()
                .post(AUTH_PATH)
                .then()
                .extract()
                .response();
    }
}
