package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import com.automation.booker.data.BookingDataFactory;
import com.automation.booker.models.Booking;
import com.automation.booker.models.BookingResponse;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("contract")
@DisplayName("Booking JSON Schema Contract Validation")
class BookingSchemaTest extends BaseTest {

    @Test
    @DisplayName("POST /booking cumple el contrato JSON Schema de BookingResponse")
    void shouldMatchCreateBookingSchema() {
        Booking newBooking = BookingDataFactory.createRandomBooking();

        Response response = bookingClient.createBooking(newBooking);
        assertThat(response.statusCode()).isEqualTo(200);

        int bookingId = response.as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        response.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-response-schema.json"));
    }

    @Test
    @DisplayName("GET /booking/{id} cumple el contrato JSON Schema de Booking")
    void shouldMatchGetBookingSchema() {
        Booking newBooking = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(newBooking).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response response = bookingClient.getBookingById(bookingId);
        assertThat(response.statusCode()).isEqualTo(200);

        response.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
    }
}
