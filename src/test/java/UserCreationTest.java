import api.UserApi;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import java.util.UUID;
import io.restassured.response.Response;

@ExtendWith(AllureJunit5.class)
public class UserCreationTest {
    private String email;
    private String password;
    private String name;
    private String accessToken;

    @BeforeEach
    public void generateTestData() {
        email = UUID.randomUUID().toString().substring(0, 8) + "@test.ru";
        password = UUID.randomUUID().toString().substring(0, 8);
        name = UUID.randomUUID().toString().substring(0, 8);
    }

    @AfterEach
    public void cleanup() {
        if (accessToken != null) {
            UserApi.deleteUser(accessToken);
        }
    }

    @Test
    public void createUserSuccessfully() {
        Response response = UserApi.createUser(email, password, name);
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));

        accessToken = response.path("accessToken");
    }

    @Test
    public void createDuplicateUserShouldFail() {
        Response createResponse = UserApi.createUser(email, password, name);
        accessToken = createResponse.path("accessToken");

        UserApi.createUser(email, password, name)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    public void createUserWithoutNameShouldFail() {
        String jsonBody = String.format("{\"email\": \"%s\", \"password\": \"%s\"}", email, password);

        given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("https://stellarburgers.nomoreparties.site/api/auth/register")
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    public void createUserWithoutPasswordShouldFail() {
        String jsonBody = String.format("{\"email\": \"%s\", \"name\": \"%s\"}", email, name);

        given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("https://stellarburgers.nomoreparties.site/api/auth/register")
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    public void createUserWithoutEmailShouldFail() {
        String jsonBody = String.format("{\"password\": \"%s\", \"name\": \"%s\"}", password, name);

        given()
                .header("Content-type", "application/json")
                .body(jsonBody)
                .when()
                .post("https://stellarburgers.nomoreparties.site/api/auth/register")
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}