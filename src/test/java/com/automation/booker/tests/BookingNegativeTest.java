package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import com.automation.booker.data.BookingDataFactory;
import com.automation.booker.models.Booking;
import com.automation.booker.models.BookingResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("negative")
@DisplayName("Booking Negative & Security Cases")
class BookingNegativeTest extends BaseTest {

    @Test
    @DisplayName("GET /booking/{id} inexistente retorna 404 Not Found")
    void shouldReturn404ForNonExistentBooking() {
        Response response = bookingClient.getBookingById(99999999);
        assertThat(response.statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("PUT /booking/{id} sin token retorna 403 Forbidden")
    void shouldReturn403OnPutWithoutAuth() {
        Booking booking = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(booking).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response response = bookingClient.updateBookingWithoutAuth(bookingId, BookingDataFactory.createRandomBooking());
        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("PATCH /booking/{id} sin token retorna 403 Forbidden")
    void shouldReturn403OnPatchWithoutAuth() {
        Booking booking = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(booking).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response response = bookingClient.partialUpdateBookingWithoutAuth(bookingId, Map.of("firstname", "Hacker"));
        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("DELETE /booking/{id} sin token retorna 403 Forbidden")
    void shouldReturn403OnDeleteWithoutAuth() {
        Booking booking = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(booking).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response response = bookingClient.deleteBookingWithoutAuth(bookingId);
        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    @DisplayName("DELETE /booking/{id} con token inválido retorna 403 Forbidden")
    void shouldReturn403OnDeleteWithInvalidToken() {
        Booking booking = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(booking).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response response = bookingClient.deleteBooking(bookingId, "invalid_token_12345");
        assertThat(response.statusCode()).isEqualTo(403);
    }
}
