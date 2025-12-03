package tests;

import Pojo.Booking;
import base.BaseTest;
import data.BookingDataProvider;
import data.NegativeTestDataProvider;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import io.qameta.allure.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Booking Management")
@Feature("Create Booking")
public class CreateBooking extends BaseTest {

    @Test(dataProvider = "DataForCreateBooking", dataProviderClass = BookingDataProvider.class, priority = 1)
    @Story("Positive booking creation")
    @Description("This test creates a booking with valid data and verifies the response")
    public void createBookingPositiveTest(Booking booking, boolean b) {
        CreateBookingPositive(booking);
    }

    @Step("Create booking for {booking.firstname} {booking.lastname}")
    private void CreateBookingPositive(Booking booking) {

        System.out.println("Creating booking for " + booking.getFirstname() + " " + booking.getLastname());

        Response response = given()
                .spec(requestSpec)
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .extract()
                .response();

        response.then().statusCode(200);

        Integer id = response.jsonPath().getInt("bookingid");
        Assert.assertNotNull(id, "Booking ID should not be null");
        Assert.assertTrue(id > 0, "Booking ID should be > 0");

        System.out.println("✔ Created bookingId: " + id);

        bookingId = id;
        BookingDataProvider.setDynamicBookingId(id);

        assertThat(response.jsonPath().getString("booking.firstname"), equalTo(booking.getFirstname()));
        assertThat(response.jsonPath().getString("booking.lastname"), equalTo(booking.getLastname()));
        assertThat(response.jsonPath().getInt("booking.totalprice"), equalTo(booking.getTotalprice()));
        assertThat(response.jsonPath().getBoolean("booking.depositpaid"), equalTo(booking.isDepositpaid()));
        assertThat(response.jsonPath().getString("booking.bookingdates.checkin"), equalTo(booking.getBookingdates().getCheckin()));
        assertThat(response.jsonPath().getString("booking.bookingdates.checkout"), equalTo(booking.getBookingdates().getCheckout()));
        assertThat(response.jsonPath().getString("booking.additionalneeds"), equalTo(booking.getAdditionalneeds()));

        System.out.println("✔ Positive create booking test passed");
    }

    @Test(dataProvider = "NegativeCreateBookingData", dataProviderClass = NegativeTestDataProvider.class, priority = 2)
    @Story("Negative booking creation")
    @Description("This test validates booking creation fails with invalid input data")
    public void createBookingNegativeTest(Booking booking, String description) {
        CreateBookingNegative(booking, description);
    }

    @Step("Run negative booking test: {description}")
    private void CreateBookingNegative(Booking booking, String description) {

        System.out.println("Running negative booking test: " + description);

        Response response = given()
                .spec(requestSpec)
                .body(booking)
                .when()
                .post("/booking")
                .then()
                .extract()
                .response();

        boolean isInvalid = booking.getFirstname() == null || booking.getFirstname().isEmpty()
                || booking.getTotalprice() < 0
                || (booking.getBookingdates() != null &&
                booking.getBookingdates().getCheckout().compareTo(booking.getBookingdates().getCheckin()) < 0);

        if (isInvalid) {
            Assert.assertNotEquals(response.statusCode(), 200,
                    "API should NOT accept invalid booking data!");
            System.out.println("✔ Negative booking test passed: " + description);
        } else {
            Assert.assertEquals(response.statusCode(), 200,
                    "API should accept valid data!");
            System.out.println("⚠ Valid data test inside negative set");
        }
    }


}
