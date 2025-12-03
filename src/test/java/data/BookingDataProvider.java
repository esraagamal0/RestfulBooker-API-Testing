package data;

import Pojo.Booking;
import Pojo.BookingDates;
import Pojo.CreatetokenPojo;
import org.testng.annotations.DataProvider;

public class BookingDataProvider {

    @DataProvider(name = "DataForCreateToken")
    public static Object[][] dataForCreateToken() {
        return new Object[][]{
                {new CreatetokenPojo("admin", "password123")},
        };
    }

    @DataProvider(name = "DataForCreateBooking")
    public static Object[][] dataForCreateBooking() {
            return new Object[][] {
                    { new Booking("Esraa", "Gamal", 300, true, new BookingDates("2025-11-21","2025-11-26"), "Breakfast & Lunch"), false }, // positive
            };
        }



    private static Integer dynamicBookingId;

    public static void setDynamicBookingId(int bookingId) {
        dynamicBookingId = bookingId;
    }

    @DataProvider(name = "DataForGetBookingByID")
    public static Object[][] dataForGetBookingByID() {
        return new Object[][] {
                { 0 }
        };
    }


    @DataProvider(name = "DataForGetBookingByName")
    public static Object[][] dataForGetBookingByName() {
        return new Object[][]{
                {"Esraa", "Gamal"}
        };
    }

    @DataProvider(name = "DataForUpdateBooking")
    public static Object[][] dataForUpdateBooking() {
        return new Object[][]{
                {new Booking("Esraa Updated", "Gamal Updated", 350, true,
                        new BookingDates("2025-11-11", "2025-11-22"),
                        "Breakfast & Dinner")},
        };
    }

    @DataProvider(name = "DataForDeleteBookingByID")
    public static Object[][] dataForDeleteBookingByID() {
        return new Object[][]{
                {dynamicBookingId}
        };
    }
}
