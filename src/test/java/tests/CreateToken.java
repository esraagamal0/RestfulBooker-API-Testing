package tests;

import Pojo.CreatetokenPojo;
import base.BaseTest;
import data.BookingDataProvider;
import data.NegativeTestDataProvider;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Epic("Authentication")
@Feature("Create Token")
public class CreateToken extends BaseTest {

    public static String token;

    @Test(dataProvider = "DataForCreateToken", dataProviderClass = BookingDataProvider.class, priority = 1)
    @Story("Positive token creation")
    @Description("This test generates a valid token for authentication")
    public void createTokenPositiveTest(CreatetokenPojo tokenBody) {
        generateToken(tokenBody);
    }
    @Step("Generate token for user: {tokenBody.username}")
    private void generateToken(CreatetokenPojo tokenBody) {
        Response response = given()
                .spec(requestSpec)
                .body(tokenBody)
                .when()
                .post("/auth")
                .then()
                .extract()
                .response();

        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("token"), notNullValue());

        token = response.path("token");
        System.out.println("✔ Token generated: " + token);
    }

    @Test(dataProvider = "NegativeCreateTokenData", dataProviderClass = NegativeTestDataProvider.class, priority = 2)
    @Story("Negative token creation")
    @Description("This test validates token creation fails with invalid credentials")
    public void createTokenNegativeTest(CreatetokenPojo tokenBody) {
        attemptTokenWithInvalidCredentials(tokenBody);
    }

    @Step("Attempt token creation with invalid credentials for user: {tokenBody.username}")
    private void attemptTokenWithInvalidCredentials(CreatetokenPojo tokenBody) {
        Response response = given()
                .spec(requestSpec)
                .body(tokenBody)
                .when()
                .post("/auth")
                .then()
                .extract()
                .response();

        response.then().statusCode(200);
        assertThat(response.jsonPath().getString("reason"), equalTo("Bad credentials"));

        System.out.println("✔ Negative token test passed" );
    }
}
