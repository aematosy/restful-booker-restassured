package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import com.automation.booker.data.BookingDataFactory;
import com.automation.booker.models.Booking;
import com.automation.booker.models.BookingId;
import com.automation.booker.models.BookingResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("regression")
@DisplayName("Booking CRUD Operations - /booking")
class BookingCrudTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("GET /booking retorna lista de IDs de reservas")
    void shouldListAllBookingIds() {
        Response response = bookingClient.getAllBookingIds();

        assertThat(response.statusCode()).isEqualTo(200);
        List<BookingId> ids = response.jsonPath().getList("", BookingId.class);
        assertThat(ids).isNotEmpty();
        assertThat(ids.get(0).bookingid()).isPositive();
    }

    @Test
    @DisplayName("POST /booking crea una reserva y GET /booking/{id} la recupera")
    void shouldCreateAndRetrieveBooking() {
        Booking newBooking = BookingDataFactory.createRandomBooking();

        Response createResponse = bookingClient.createBooking(newBooking);
        assertThat(createResponse.statusCode()).isEqualTo(200);

        BookingResponse created = createResponse.as(BookingResponse.class);
        trackBookingForCleanup(created.bookingid());

        assertThat(created.bookingid()).isPositive();
        assertThat(created.booking()).isEqualTo(newBooking);

        Response getResponse = bookingClient.getBookingById(created.bookingid());
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.as(Booking.class)).isEqualTo(newBooking);
    }

    @Test
    @DisplayName("GET /booking?firstname&lastname filtra correctamente la reserva creada")
    void shouldFilterBookingByName() {
        String uniqueSuffix = String.valueOf(System.currentTimeMillis());
        Booking newBooking = BookingDataFactory.createBookingWithCustomNames(
                "Carlos" + uniqueSuffix,
                "QA" + uniqueSuffix
        );

        Response createResponse = bookingClient.createBooking(newBooking);
        assertThat(createResponse.statusCode()).isEqualTo(200);
        int bookingId = createResponse.as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Response filterResponse = bookingClient.getBookingIdsByQuery(Map.of(
                "firstname", newBooking.firstname(),
                "lastname", newBooking.lastname()
        ));

        assertThat(filterResponse.statusCode()).isEqualTo(200);
        List<Integer> matchedIds = filterResponse.jsonPath().getList("bookingid");
        assertThat(matchedIds).contains(bookingId);
    }

    @Test
    @DisplayName("PUT /booking/{id} actualiza completamente una reserva existente")
    void shouldUpdateBookingWithPut() {
        Booking initial = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(initial).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Booking updated = BookingDataFactory.createRandomBooking();
        Response putResponse = bookingClient.updateBooking(bookingId, updated, getAuthToken());

        assertThat(putResponse.statusCode()).isEqualTo(200);
        assertThat(putResponse.as(Booking.class)).isEqualTo(updated);
    }

    @Test
    @DisplayName("PATCH /booking/{id} actualiza parcialmente una reserva existente")
    void shouldPartiallyUpdateBookingWithPatch() {
        Booking initial = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(initial).as(BookingResponse.class).bookingid();
        trackBookingForCleanup(bookingId);

        Map<String, Object> patchPayload = Map.of(
                "firstname", "UpdatedName",
                "totalprice", 777
        );

        Response patchResponse = bookingClient.partialUpdateBooking(bookingId, patchPayload, getAuthToken());
        assertThat(patchResponse.statusCode()).isEqualTo(200);

        Booking result = patchResponse.as(Booking.class);
        assertThat(result.firstname()).isEqualTo("UpdatedName");
        assertThat(result.totalprice()).isEqualTo(777);
        assertThat(result.lastname()).isEqualTo(initial.lastname());
    }

    @Test
    @DisplayName("DELETE /booking/{id} elimina la reserva y GET posterior retorna 404")
    void shouldDeleteBookingAndVerifyNotFound() {
        Booking initial = BookingDataFactory.createRandomBooking();
        int bookingId = bookingClient.createBooking(initial).as(BookingResponse.class).bookingid();

        Response deleteResponse = bookingClient.deleteBooking(bookingId, getAuthToken());
        assertThat(deleteResponse.statusCode()).isEqualTo(201);
        assertThat(deleteResponse.asString()).isEqualTo("Created");

        Response getAfterDelete = bookingClient.getBookingById(bookingId);
        assertThat(getAfterDelete.statusCode()).isEqualTo(404);
    }
}
