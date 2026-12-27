package com.automation.booker.data;

import com.automation.booker.models.Booking;
import com.automation.booker.models.BookingDates;
import net.datafaker.Faker;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public final class BookingDataFactory {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final List<String> ADDITIONAL_NEEDS = List.of(
            "Breakfast", "Late Checkout", "Airport Pickup", "Extra Bed", "Dinner Included"
    );

    private BookingDataFactory() {}

    public static Booking createRandomBooking() {
        LocalDate checkin = LocalDate.now().plusDays(FAKER.number().numberBetween(1, 30));
        LocalDate checkout = checkin.plusDays(FAKER.number().numberBetween(2, 10));

        return new Booking(
                FAKER.name().firstName(),
                FAKER.name().lastName(),
                FAKER.number().numberBetween(80, 950),
                FAKER.bool().bool(),
                new BookingDates(checkin.toString(), checkout.toString()),
                ADDITIONAL_NEEDS.get(FAKER.number().numberBetween(0, ADDITIONAL_NEEDS.size()))
        );
    }

    public static Booking createBookingWithCustomNames(String firstName, String lastName) {
        LocalDate checkin = LocalDate.now().plusDays(5);
        LocalDate checkout = checkin.plusDays(4);

        return new Booking(
                firstName,
                lastName,
                250,
                true,
                new BookingDates(checkin.toString(), checkout.toString()),
                "Breakfast"
        );
    }
}
