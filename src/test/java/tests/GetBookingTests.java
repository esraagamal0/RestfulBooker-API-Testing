package tests;

import base.BaseTest;
import data.BookingDataProvider;
import data.NegativeTestDataProvider;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Booking Management")
@Feature("Get Booking")
public class GetBookingTests extends BaseTest {

    @Test(dataProvider = "DataForGetBookingByID", dataProviderClass = BookingDataProvider.class,
            dependsOnMethods = "tests.CreateBooking.createBookingPositiveTest", priority = 1)
    @Story("Get booking by ID")
    @Description("Fetch a booking by ID and verify the response contains correct data")
    public void getBookingByIdTest(Integer idFromDP) {
        performGetBookingById(idFromDP);
    }

    @Step("Fetching booking with ID: {idFromDP}")
    private void performGetBookingById(Integer idFromDP) {
        int idToUse = (idFromDP == null || idFromDP == 0) ? bookingId : idFromDP;
        System.out.println("Fetching booking with ID: " + idToUse);

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/booking/" + idToUse)
                .then()
                .extract()
                .response();

        response.then().statusCode(200);

        assertThat(response.jsonPath().getString("firstname"), notNullValue());
        assertThat(response.jsonPath().getString("lastname"), notNullValue());

        System.out.println("✔ Successfully retrieved booking ID: " + idToUse);
    }

    @Test(dataProvider = "DataForGetBookingByName", dataProviderClass = BookingDataProvider.class,
            dependsOnMethods = "tests.CreateBooking.createBookingPositiveTest", priority = 2)
    @Story("Get booking by name")
    @Description("Fetch booking(s) by first and last name and verify the response")
    public void getBookingByNameTest(String firstname, String lastname) {
        performGetBookingByName(firstname, lastname);
    }

    @Step("Searching booking by name: {firstname} {lastname}")
    private void performGetBookingByName(String firstname, String lastname) {
        Response response = given()
                .spec(requestSpec)
                .queryParam("firstname", firstname)
                .queryParam("lastname", lastname)
                .when()
                .get("/booking")
                .then().log().all()
                .statusCode(200)
                .extract().response();

        List<Integer> ids = response.jsonPath().getList("bookingid");
        System.out.println("Returned IDs: " + ids);

        if (firstname.equals("Esraa") && lastname.equals("Gamal")) {
            assertThat("Booking ID must appear in search results", ids, hasItem(bookingId));
            System.out.println("✔ Booking found by name successfully");
        } else {
            assertThat("List should be empty for wrong name", ids, empty());
            System.out.println("✔ No booking found for this name (correct behavior)");
        }
    }

    @Test(dataProvider = "NegativeGetBookingData", dataProviderClass = NegativeTestDataProvider.class, priority = 3)
    @Story("Negative get booking tests")
    @Description("Validate that invalid booking IDs or names return correct responses")
    public void getBookingNegativeTests(Object... data) {
        performGetBookingNegative(data);
    }

    @Step("Running negative test for booking: {data}")
    private void performGetBookingNegative(Object... data) {
        if (data.length == 2) {
            int id = (Integer) data[0];
            String desc = (String) data[1];

            System.out.println("Running negative test: " + desc + " (ID=" + id + ")");

            Response response = given()
                    .spec(requestSpec)
                    .when()
                    .get("/booking/" + id)
                    .then()
                    .extract()
                    .response();

            assertThat(response.statusCode(), is(404));
            System.out.println("✔ " + desc + " passed");

        } else if (data.length == 3) {
            String firstname = (String) data[0];
            String lastname = (String) data[1];
            String desc = (String) data[2];

            System.out.println("Running negative test: " + desc + " (Name=" + firstname + " " + lastname + ")");

            Response response = given()
                    .spec(requestSpec)
                    .queryParam("firstname", firstname)
                    .queryParam("lastname", lastname)
                    .when()
                    .get("/booking")
                    .then()
                    .extract()
                    .response();

            List<Integer> ids = response.jsonPath().getList("bookingid");
            assertThat(ids, empty());
            System.out.println("✔ " + desc + " passed");
        }
    }
}
