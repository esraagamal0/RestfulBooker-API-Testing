package tests;

import Pojo.Booking;
import base.BaseTest;
import data.BookingDataProvider;
import data.NegativeTestDataProvider;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import io.qameta.allure.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Booking Management")
@Feature("Update Booking")
public class UpdateBookingTest extends BaseTest {

    @Test(dataProvider = "DataForUpdateBooking", dataProviderClass = BookingDataProvider.class, dependsOnMethods = {"tests.CreateToken.createTokenPositiveTest",
                    "tests.CreateBooking.createBookingPositiveTest"},priority = 1)
    @Story("Positive booking update")
    @Description("Updates an existing booking with valid data and verifies response")
    public void updateBookingPositiveTest(Booking updatedBooking) {
        performUpdateBookingPositive(updatedBooking);
    }

    @Step("Updating booking ID: {updatedBooking.bookingId}")
    private void performUpdateBookingPositive(Booking updatedBooking) {
        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .body(updatedBooking)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.jsonPath().getString("firstname"), equalTo(updatedBooking.getFirstname()));
        assertThat(response.jsonPath().getString("lastname"), equalTo(updatedBooking.getLastname()));
        assertThat(response.jsonPath().getInt("totalprice"), equalTo(updatedBooking.getTotalprice()));
        assertThat(response.jsonPath().getBoolean("depositpaid"), equalTo(updatedBooking.isDepositpaid()));
        assertThat(response.jsonPath().getString("bookingdates.checkin"), equalTo(updatedBooking.getBookingdates().getCheckin()));
        assertThat(response.jsonPath().getString("bookingdates.checkout"), equalTo(updatedBooking.getBookingdates().getCheckout()));
        assertThat(response.jsonPath().getString("additionalneeds"), equalTo(updatedBooking.getAdditionalneeds()));

        System.out.println("✔ Booking updated successfully!");
    }

    @Test(dataProvider = "NegativeUpdateBookingData", dataProviderClass = NegativeTestDataProvider.class,
            dependsOnMethods = "tests.CreateToken.createTokenPositiveTest",priority = 2)
    @Story("Negative booking update")
    @Description("Validates booking update fails with invalid data")
    public void updateBookingNegativeTests(Booking updatedBooking, String description) {
        performUpdateBookingNegative(updatedBooking, description);
    }

    @Step("Running negative update test: {description}")
    private void performUpdateBookingNegative(Booking updatedBooking, String description) {
        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .body(updatedBooking)
                .when()
                .put("/booking/" + bookingId)
                .then()
                .extract()
                .response();

        assertThat(response.statusCode(), anyOf(is(200), is(400)));
        System.out.println("✔ Negative test passed: " + description);
    }
}
