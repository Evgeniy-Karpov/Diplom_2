package api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import java.util.List;
import static io.restassured.RestAssured.given;

public class OrderApi {
    private static final String BASE_URL = "https://stellarburgers.nomoreparties.site";
    private static final String ORDERS_ENDPOINT = "/api/orders";

    @Step("Создать заказ с авторизацией")
    public static Response createOrderWithAuth(String accessToken, List<String> ingredients) {
        return given()
                .header("Authorization", accessToken)
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(createOrderBody(ingredients))
                .when()
                .post(ORDERS_ENDPOINT);
    }

    @Step("Создать заказ без авторизации")
    public static Response createOrderWithoutAuth(List<String> ingredients) {
        return given()
                .header("Content-type", "application/json")
                .baseUri(BASE_URL)
                .body(createOrderBody(ingredients))
                .when()
                .post(ORDERS_ENDPOINT);
    }

    @Step("Получить список ингредиентов")
    public static Response getIngredients() {
        return given()
                .baseUri(BASE_URL)
                .when()
                .get("/api/ingredients");
    }

    private static String createOrderBody(List<String> ingredients) {
        if (ingredients == null || ingredients.isEmpty()) {
            return "{\"ingredients\": []}";
        }
        return String.format("{\"ingredients\": [\"%s\"]}", String.join("\",\"", ingredients));
    }

    @Step("Получить заказы пользователя (с авторизацией)")
    public static Response getUserOrdersWithAuth(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .baseUri(BASE_URL)
                .when()
                .get(ORDERS_ENDPOINT);
    }

    @Step("Получить заказы пользователя (без авторизации)")
    public static Response getUserOrdersWithoutAuth() {
        return given()
                .baseUri(BASE_URL)
                .when()
                .get(ORDERS_ENDPOINT);
    }

}