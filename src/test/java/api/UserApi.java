package api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.SC_ACCEPTED;

public class UserApi {
    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site";
    private static final String REGISTER_ENDPOINT = "/api/auth/register";
    private static final String LOGIN_ENDPOINT = "/api/auth/login";

    @Step("Создать пользователя")
    public static Response createUser(String email, String password, String name) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(String.format("{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                        email, password, name))
                .when()
                .post(REGISTER_ENDPOINT);
    }

    @Step("Удалить пользователя")
    public static void deleteUser(String accessToken) {
        given()
                .header("Authorization", accessToken)
                .baseUri(BASE_URL)
                .when()
                .delete("/api/auth/user")
                .then()
                .statusCode(SC_ACCEPTED);
    }

    @Step("Логин пользователя")
    public static Response login(String email, String password) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(Map.of("email", email, "password", password))
                .when()
                .post(LOGIN_ENDPOINT);
    }

    @Step("Получить данные пользователя")
    public static Response getUserData(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .baseUri(BASE_URL)
                .when()
                .get("/api/auth/user");
    }

    @Step("Обновить данные пользователя (с авторизацией)")
    public static Response updateUserData(String accessToken, String newEmail, String newName, String newPassword) {
        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(createUpdateBody(newEmail, newName, newPassword))
                .when()
                .patch("/api/auth/user");
    }

    @Step("Обновить данные пользователя (без авторизации)")
    public static Response updateUserDataWithoutAuth(String newEmail, String newName, String newPassword) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(createUpdateBody(newEmail, newName, newPassword))
                .when()
                .patch("/api/auth/user");
    }

    private static Map<String, String> createUpdateBody(String email, String name, String password) {
        Map<String, String> body = new HashMap<>();
        if (email != null) body.put("email", email);
        if (name != null) body.put("name", name);
        if (password != null) body.put("password", password);
        return body;
    }
}