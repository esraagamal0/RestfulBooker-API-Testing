package base;

import io.qameta.allure.restassured.AllureRestAssured;
import io.qameta.allure.testng.AllureTestNg;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

import static io.restassured.RestAssured.given;
@Listeners({AllureTestNg.class})
public class BaseTest {

    protected String BASE_URI = "https://restful-booker.herokuapp.com";
    protected RequestSpecification requestSpec;
    public static Integer bookingId;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URI;

        requestSpec = given()
                .contentType("application/json")
                .log().all()
                .filter(new AllureRestAssured());

    }


}
