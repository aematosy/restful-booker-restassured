package com.automation.booker.client;

import com.automation.booker.config.SpecFactory;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class PingClient {

    public Response ping() {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .when()
                .get("/ping")
                .then()
                .extract()
                .response();
    }
}
