package com.automation.booker.client;

import com.automation.booker.config.SpecFactory;
import com.automation.booker.models.Booking;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient {

    private static final String BOOKING_PATH = "/booking";
    private static final String BOOKING_BY_ID_PATH = "/booking/{id}";

    public Response getAllBookingIds() {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .when()
                .get(BOOKING_PATH)
                .then()
                .extract()
                .response();
    }

    public Response getBookingIdsByQuery(Map<String, Object> queryParams) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .queryParams(queryParams)
                .when()
                .get(BOOKING_PATH)
                .then()
                .extract()
                .response();
    }

    public Response getBookingById(int bookingId) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .get(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response createBooking(Booking booking) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .body(booking)
                .when()
                .post(BOOKING_PATH)
                .then()
                .extract()
                .response();
    }

    public Response updateBooking(int bookingId, Booking booking, String token) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response updateBookingWithoutAuth(int bookingId, Booking booking) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
                .body(booking)
                .when()
                .put(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response partialUpdateBooking(int bookingId, Map<String, Object> fields, String token) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .body(fields)
                .when()
                .patch(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response partialUpdateBookingWithoutAuth(int bookingId, Map<String, Object> fields) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
                .body(fields)
                .when()
                .patch(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .when()
                .delete(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }

    public Response deleteBookingWithoutAuth(int bookingId) {
        return given()
                .spec(SpecFactory.baseRequestSpec())
                .pathParam("id", bookingId)
                .when()
                .delete(BOOKING_BY_ID_PATH)
                .then()
                .extract()
                .response();
    }
}
