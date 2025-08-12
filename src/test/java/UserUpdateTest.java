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

@ExtendWith(AllureJunit5.class)
public class UserUpdateTest {
    private String email;
    private String password;
    private String name;
    private String accessToken;

    @BeforeEach
    @Step("Создание тестового пользователя")
    void setUp() {
        email = UUID.randomUUID().toString().substring(0, 8) + "@test.ru";
        password = UUID.randomUUID().toString().substring(0, 8);
        name = UUID.randomUUID().toString().substring(0, 8);

        var response = UserApi.createUser(email, password, name);
        accessToken = response.path("accessToken");
    }

    @AfterEach
    @Step("Удаление тестового пользователя")
    void tearDown() {
        if (accessToken != null) {
            UserApi.deleteUser(accessToken);
        }
    }

    @Test
    @Step("Успешное обновление email")
    void updateUserEmail() {
        String newEmail = "updated_" + email;
        UserApi.updateUserData(accessToken, newEmail, null, null)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail));
    }

    @Test
    @Step("Успешное обновление имени")
    void updateUserName() {
        String newName = "updated_" + name;
        UserApi.updateUserData(accessToken, null, newName, null)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("user.name", equalTo(newName));
    }

    @Test
    @Step("Успешное обновление пароля")
    void updateUserPassword() {
        String newPassword = "new_" + password;
        UserApi.updateUserData(accessToken, null, null, newPassword)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @Step("Обновление данных без авторизации")
    void updateUserDataWithoutAuth() {
        UserApi.updateUserDataWithoutAuth("any@test.ru", "any_name", "any_password")
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @Step("Попытка изменить email на уже занятый")
    void updateUserWithExistingEmail() {
        String existingEmail = "existing_" + email;
        UserApi.createUser(existingEmail, password, name);

        UserApi.updateUserData(accessToken, existingEmail, null, null)
                .then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User with such email already exists"));
    }

    @Test
    @Step("Проверка неизменности данных после неудачного обновления")
    void verifyDataNotChangedAfterFailedUpdate() {
        String originalEmail = email;
        String originalName = name;

        UserApi.updateUserDataWithoutAuth("skynet@test.ru", "terminator", null)
                .then()
                .statusCode(SC_UNAUTHORIZED);

        UserApi.getUserData(accessToken)
                .then()
                .body("user.email", equalTo(originalEmail))
                .body("user.name", equalTo(originalName));
    }
}