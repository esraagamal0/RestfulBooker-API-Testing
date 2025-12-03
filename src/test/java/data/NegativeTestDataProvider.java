package data;

import Pojo.Booking;
import Pojo.BookingDates;
import Pojo.CreatetokenPojo;
import org.testng.annotations.DataProvider;

public class NegativeTestDataProvider {

    @DataProvider(name = "NegativeCreateTokenData")
    public static Object[][] negativeCreateTokenData() {
        return new Object[][] {
                { new CreatetokenPojo("admin", "wrongPassword") },
                { new CreatetokenPojo("wrongUser", "password123") },
                { new CreatetokenPojo("", "") }
        };
    }

    @DataProvider(name = "NegativeCreateBookingData")
    public static Object[][] negativeCreateBookingData() {
        return new Object[][] {
                { new Booking("", "Gamal", 300, true, new BookingDates("2025-11-21","2025-11-26"), "Breakfast"), "Empty firstname" },
                { new Booking("Esraa", "Gamal", -100, true, new BookingDates("2025-11-21","2025-11-26"), "Breakfast"), "Negative totalprice" },
                { new Booking("Esraa", "Gamal", 300, true, new BookingDates("2025-11-26","2025-11-21"), "Breakfast"), "Checkout before checkin" },
                { new Booking("Esraa", "Gamal", 300, true, null, "Breakfast"), "Null bookingdates" }
        };
    }

    @DataProvider(name = "NegativeUpdateBookingData")
    public static Object[][] negativeUpdateBookingData() {
        return new Object[][] {
                { new Booking("", "Updated", 200, true, new BookingDates("2025-11-21","2025-11-26"), "Lunch"), "Empty firstname" },
                { new Booking("Esraa", "Updated", 200, true, new BookingDates("2025-11-26","2025-11-21"), "Lunch"), "Checkout before checkin" },
                { new Booking("Esraa", "Updated", 200, true, null, "Lunch"), "Null bookingdates" }
        };
    }


    @DataProvider(name = "NegativePartialUpdateBookingData")
    public static Object[][] negativePartialUpdateBookingData() {
        return new Object[][] {
                { new Booking("", null, 0, true, null, null), "Empty firstname, missing other fields" },
                { new Booking(null, "", 0, true, null, null), "Empty lastname, missing other fields" },
                { new Booking(null, null, -200, true, null, null), "Negative totalprice only" }
        };
    }

    @DataProvider(name = "NegativeDeleteBookingData")
    public static Object[][] negativeDeleteBookingData() {
        return new Object[][] {
                { 999999, "Non-existent booking ID" },
                { null, "Null ID" }
        };
    }

    @DataProvider(name = "NegativeGetBookingData")
    public static Object[][] negativeGetBookingData() {
        return new Object[][] {
                { 999999, "Non-existent booking ID" },
                { "WrongFirstname", "WrongLastname", "Non-existent name search" }
        };
    }
}
