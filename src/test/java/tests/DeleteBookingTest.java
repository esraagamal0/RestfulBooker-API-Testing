package tests;

import base.BaseTest;
import data.BookingDataProvider;
import data.NegativeTestDataProvider;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import io.qameta.allure.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;

@Epic("Booking Management")
@Feature("Delete Booking")
public class DeleteBookingTest extends BaseTest {

    @Test(dataProvider = "DataForDeleteBookingByID", dataProviderClass = BookingDataProvider.class,
            dependsOnMethods = {"tests.CreateToken.createTokenPositiveTest", "tests.CreateBooking.createBookingPositiveTest"})
    @Story("Positive booking deletion")
    @Description("Deletes an existing booking successfully")
    public void deleteBookingPositiveTest(Integer bookingIdToDelete) {
        performPositiveDelete(bookingIdToDelete);
    }

    @Step("Deleting booking with ID: {idToUse}")
    private void performPositiveDelete(Integer bookingIdToDelete) {
        int idToUse = (bookingIdToDelete == null || bookingIdToDelete == 0) ? bookingId : bookingIdToDelete;

        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .when()
                .delete("/booking/" + idToUse)
                .then()
                .extract()
                .response();

        Assert.assertEquals(response.statusCode(), 201, " Booking deletion failed");

        System.out.println("✔ Booking deleted successfully!");
        bookingId = null;
    }

    @Test(dataProvider = "NegativeDeleteBookingData", dataProviderClass = NegativeTestDataProvider.class,
            dependsOnMethods = "tests.CreateToken.createTokenPositiveTest")
    @Story("Negative booking deletion")
    @Description("Validates deletion fails with invalid or non-existent booking IDs")
    public void deleteBookingNegativeTest(Integer bookingIdToDelete, String description) {
        performNegativeDelete(bookingIdToDelete, description);
    }

    @Step("Attempt negative delete for booking ID: {idToUse} (Scenario: {description})")
    private void performNegativeDelete(Integer bookingIdToDelete, String description) {
        int idToUse = (bookingIdToDelete == null || bookingIdToDelete == 0) ? 0 : bookingIdToDelete;

        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .when()
                .delete("/booking/" + idToUse)
                .then()
                .extract()
                .response();

        assertThat(response.statusCode(), anyOf(is(404), is(405)));
        System.out.println("✔ Negative delete test passed: " + description);
    }
}
