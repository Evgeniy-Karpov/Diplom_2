import api.UserApi;
import io.qameta.allure.Step;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.equalTo;
import java.util.UUID;
import io.restassured.response.Response;

@ExtendWith(AllureJunit5.class)
public class UserLoginTest {
    private String email;
    private String password;
    private String name;
    private String accessToken;

    @BeforeEach
    @Step("Создание тестового пользователя")
    public void createTestUser() {
        email = UUID.randomUUID().toString().substring(0, 8) + "@test.ru";
        password = UUID.randomUUID().toString().substring(0, 8);
        name = UUID.randomUUID().toString().substring(0, 8);

        Response response = UserApi.createUser(email, password, name);
        accessToken = response.path("accessToken");
    }

    @AfterEach
    @Step("Удаление тестового пользователя")
    public void deleteTestUser() {
        if (accessToken != null) {
            UserApi.deleteUser(accessToken);
        }
    }

    @Test
    @Step("Логин под существующим пользователем")
    public void loginWithValidCredentials() {
        Response response = UserApi.login(email, password);
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name));
    }

    @Test
    @Step("Логин с неверным паролем")
    public void loginWithInvalidPassword() {
        String invalidPassword = "invalid_" + password;
        UserApi.login(email, invalidPassword)
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

}