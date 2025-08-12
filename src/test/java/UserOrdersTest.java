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
public class UserOrdersTest {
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

        // Получаем валидные ингредиенты
        var ingredientsResponse = OrderApi.getIngredients();
        validIngredients = ingredientsResponse.path("data._id");

        // Создаем тестовые заказы
        OrderApi.createOrderWithAuth(accessToken, validIngredients.subList(0, 2));
        OrderApi.createOrderWithAuth(accessToken, validIngredients.subList(1, 3));
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void tearDown() {
        if (accessToken != null) {
            UserApi.deleteUser(accessToken);
        }
    }

    @Test
    @Step("Получение заказов авторизованного пользователя")
    void getUserOrdersWithAuth() {
        OrderApi.getUserOrdersWithAuth(accessToken)
                .then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("orders", hasSize(greaterThanOrEqualTo(2)))
                .body("orders[0].number", notNullValue())
                .body("orders[0].status", anyOf(equalTo("done"), equalTo("pending")))
                .body("total", greaterThanOrEqualTo(2))
                .body("totalToday", greaterThanOrEqualTo(2));
    }

    @Test
    @Step("Попытка получения заказов без авторизации")
    void getUserOrdersWithoutAuth() {
        OrderApi.getUserOrdersWithoutAuth()
                .then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @Step("Проверка структуры заказа")
    void checkOrderStructure() {
        OrderApi.getUserOrdersWithAuth(accessToken)
                .then()
                .body("orders[0]._id", notNullValue())
                .body("orders[0].ingredients", not(empty()))
                .body("orders[0].createdAt", matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z"))
                .body("orders[0].updatedAt", matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z"));
    }
}