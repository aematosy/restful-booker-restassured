package com.automation.booker.tests;

import com.automation.booker.base.BaseTest;
import com.automation.booker.data.BookingDataFactory;
import com.automation.booker.models.Booking;
import com.automation.booker.models.BookingResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@DisplayName("End-to-End Booking Lifecycle")
class BookingE2ETest extends BaseTest {

    @Test
    @DisplayName("Flujo E2E completo: Ping -> Auth -> Create -> Get -> Filter -> PUT -> PATCH -> Delete -> Verify 404")
    void shouldExecuteFullBookingLifecycle() {
        // 1. Health Check
        Response pingResponse = pingClient.ping();
        assertThat(pingResponse.statusCode()).isEqualTo(201);

        // 2. Autenticación (generar token)
        String token = getAuthToken();
        assertThat(token).isNotBlank();

        // 3. Crear reserva (POST /booking)
        String suffix = String.valueOf(System.currentTimeMillis());
        Booking initialBooking = BookingDataFactory.createBookingWithCustomNames(
                "Adrian" + suffix,
                "E2E" + suffix
        );
        Response createResponse = bookingClient.createBooking(initialBooking);
        assertThat(createResponse.statusCode()).isEqualTo(200);

        BookingResponse created = createResponse.as(BookingResponse.class);
        int bookingId = created.bookingid();
        trackBookingForCleanup(bookingId);
        assertThat(bookingId).isPositive();
        assertThat(created.booking()).isEqualTo(initialBooking);

        // 4. Consultar reserva creada (GET /booking/{id})
        Response getResponse = bookingClient.getBookingById(bookingId);
        assertThat(getResponse.statusCode()).isEqualTo(200);
        assertThat(getResponse.as(Booking.class)).isEqualTo(initialBooking);

        // 5. Filtrar reserva por nombre y apellido (GET /booking?firstname&lastname)
        Response filterResponse = bookingClient.getBookingIdsByQuery(Map.of(
                "firstname", initialBooking.firstname(),
                "lastname", initialBooking.lastname()
        ));
        assertThat(filterResponse.statusCode()).isEqualTo(200);
        List<Integer> matchedIds = filterResponse.jsonPath().getList("bookingid");
        assertThat(matchedIds).contains(bookingId);

        // 6. Actualización completa (PUT /booking/{id})
        Booking fullUpdate = BookingDataFactory.createRandomBooking();
        Response putResponse = bookingClient.updateBooking(bookingId, fullUpdate, token);
        assertThat(putResponse.statusCode()).isEqualTo(200);
        assertThat(putResponse.as(Booking.class)).isEqualTo(fullUpdate);

        // 7. Actualización parcial (PATCH /booking/{id})
        Map<String, Object> partialUpdate = Map.of(
                "additionalneeds", "Late Checkout + Spa",
                "depositpaid", false
        );
        Response patchResponse = bookingClient.partialUpdateBooking(bookingId, partialUpdate, token);
        assertThat(patchResponse.statusCode()).isEqualTo(200);
        Booking afterPatch = patchResponse.as(Booking.class);
        assertThat(afterPatch.additionalneeds()).isEqualTo("Late Checkout + Spa");
        assertThat(afterPatch.depositpaid()).isFalse();
        assertThat(afterPatch.firstname()).isEqualTo(fullUpdate.firstname());

        // 8. Eliminar reserva (DELETE /booking/{id})
        Response deleteResponse = bookingClient.deleteBooking(bookingId, token);
        assertThat(deleteResponse.statusCode()).isEqualTo(201);
        assertThat(deleteResponse.asString()).isEqualTo("Created");
        untrackBooking(bookingId);

        // 9. Verificar que la reserva ya no existe (GET /booking/{id} -> 404)
        Response getAfterDelete = bookingClient.getBookingById(bookingId);
        assertThat(getAfterDelete.statusCode()).isEqualTo(404);
    }
}
