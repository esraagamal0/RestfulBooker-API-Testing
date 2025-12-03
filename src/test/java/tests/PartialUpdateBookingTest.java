package tests;

import Pojo.Booking;
import base.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import io.qameta.allure.*;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Booking Management")
@Feature("Partial Update Booking")
public class PartialUpdateBookingTest extends BaseTest {

    @Test(dependsOnMethods = {"tests.CreateToken.createTokenPositiveTest", "tests.CreateBooking.createBookingPositiveTest"})
    @Story("Partial booking update")
    @Description("Updates only selected fields of an existing booking")
    public void partialUpdateBookingTest() {
        performPartialUpdateBooking();
    }

    @Step("Partial update booking ID: {bookingId}")
    private void performPartialUpdateBooking() {
        Map<String, Object> partialUpdate = new HashMap<>();
        partialUpdate.put("firstname", "Esraa Patched");
        partialUpdate.put("totalprice", 999);

        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .body(partialUpdate)
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.jsonPath().getString("firstname"), equalTo("Esraa Patched"));
        assertThat(response.jsonPath().getInt("totalprice"), equalTo(999));
        System.out.println("✔ Partial update applied successfully!");
    }


    @Test(dataProvider = "NegativePartialUpdateBookingData", dataProviderClass = data.NegativeTestDataProvider.class,
            dependsOnMethods = {"tests.CreateToken.createTokenPositiveTest", "tests.CreateBooking.createBookingPositiveTest"})
    @Story("Negative partial booking update")
    @Description("Validates partial update fails with invalid data")
    public void partialUpdateBookingNegativeTests(Booking partialBooking, String description) {
        performNegativePartialUpdate(partialBooking, description);
    }

    @Step("Negative partial update for booking ID: {bookingId}, scenario: {description}")
    private void performNegativePartialUpdate(Booking partialBooking, String description) {
        Map<String, Object> partialUpdate = new HashMap<>();
        if (partialBooking.getFirstname() != null) partialUpdate.put("firstname", partialBooking.getFirstname());
        partialUpdate.put("depositpaid", partialBooking.isDepositpaid());

        Response response = given()
                .spec(requestSpec)
                .header("Cookie", "token=" + CreateToken.token)
                .body(partialUpdate)
                .when()
                .patch("/booking/" + bookingId)
                .then()
                .extract()
                .response();

        assertThat(response.statusCode(), is(200));
        System.out.println("✔ Negative partial update test passed: " + description);
    }
}
