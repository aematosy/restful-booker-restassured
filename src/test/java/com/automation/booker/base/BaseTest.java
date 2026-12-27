package com.automation.booker.base;

import com.automation.booker.client.AuthClient;
import com.automation.booker.client.BookingClient;
import com.automation.booker.client.PingClient;
import com.automation.booker.config.ConfigManager;
import com.automation.booker.extensions.ExtentTestExtension;
import com.automation.booker.models.AuthRequest;
import com.automation.booker.models.AuthResponse;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(ExtentTestExtension.class)
public abstract class BaseTest {

    protected final PingClient pingClient = new PingClient();
    protected final AuthClient authClient = new AuthClient();
    protected final BookingClient bookingClient = new BookingClient();

    private final List<Integer> bookingsToCleanup = new ArrayList<>();
    private String cachedToken;

    protected String getAuthToken() {
        if (cachedToken == null || cachedToken.isBlank()) {
            AuthRequest request = new AuthRequest(
                    ConfigManager.getAuthUsername(),
                    ConfigManager.getAuthPassword()
            );
            Response response = authClient.createToken(request);
            assertThat(response.statusCode()).isEqualTo(200);
            AuthResponse authResponse = response.as(AuthResponse.class);
            assertThat(authResponse.token()).isNotBlank();
            cachedToken = authResponse.token();
        }
        return cachedToken;
    }

    protected void trackBookingForCleanup(int bookingId) {
        bookingsToCleanup.add(bookingId);
    }

    protected void untrackBooking(int bookingId) {
        bookingsToCleanup.remove(Integer.valueOf(bookingId));
    }

    @AfterEach
    void cleanupCreatedBookings() {
        if (!bookingsToCleanup.isEmpty()) {
            String token = getAuthToken();
            for (Integer id : new ArrayList<>(bookingsToCleanup)) {
                bookingClient.deleteBooking(id, token);
            }
            bookingsToCleanup.clear();
        }
    }
}
