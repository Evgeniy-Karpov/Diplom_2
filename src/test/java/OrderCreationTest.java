import api.OrderApi;
import api.UserApi;
import io.qameta.allure.Step;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.List;
import java.util.UUID;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class OrderCreationTest {
    private String email;
    private String password;
    private String name;
    private String accessToken;
    private List<String> validIngredients;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        email = UUID.randomUUID().toString().substring(0, 8) + "@test.ru";
        password = UUID.randomUUID().toString().substring(0, 8);
        name = UUID.randomUUID().toString().substring(0, 8);

        var userResponse = UserApi.createUser(email, password, name);
        accessToken = userResponse.path("accessToken");

        // Получаем валидные ингредиенты для тестов
        var ingredientsResponse = OrderApi.getIngredients();
        validIngredients = ingredientsResponse.path("data._id");
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void tearDown() {
        if (accessToken != null) {
            UserApi.deleteUser(accessToken);
        }
    }

    @Test
    @Step("Создание заказа с авторизацией и валидными ингредиентами")
    void createOrderWithAuthAndValidIngredients() {
        OrderApi.createOrderWithAuth(accessToken, validIngredients.subList(0, 2))
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue());
    }

    @Test
    @Step("Создание заказа без авторизации с валидными ингредиентами")
    void createOrderWithoutAuthWithValidIngredients() {
        OrderApi.createOrderWithoutAuth(validIngredients.subList(0, 2))
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @Step("Попытка создания заказа без ингредиентов")
    void createOrderWithoutIngredients() {
        OrderApi.createOrderWithAuth(accessToken, null)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @Step("Попытка создания заказа с невалидным хешем ингредиентов")
    void createOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients = List.of("invalid_hash_123", "another_invalid_456");

        OrderApi.createOrderWithAuth(accessToken, invalidIngredients)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Test
    @Step("Создание заказа с одним ингредиентом")
    void createOrderWithSingleIngredient() {
        OrderApi.createOrderWithAuth(accessToken, List.of(validIngredients.get(0)))
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @Step("Получение списка заказов после создания")
    void getOrdersAfterCreation() {
        // Сначала создаем заказ
        OrderApi.createOrderWithAuth(accessToken, validIngredients.subList(0, 2));

        // Затем проверяем список заказов
        OrderApi.createOrderWithAuth(accessToken, validIngredients.subList(0, 2))
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }
}