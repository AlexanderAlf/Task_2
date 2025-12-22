package api.tests;

import api.models.Order;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class OrderTest extends BaseTest {

    private final String ingredientType;
    private final int expectedStatusCode;
    private final boolean withAuth;

    private static List<String> validIngredients = Arrays.asList(
            "60d3463f7034a000269f45e7",
            "60d3463f7034a000269f45e9"
    );

    public OrderTest(String ingredientType, int expectedStatusCode, boolean withAuth) {
        this.ingredientType = ingredientType;
        this.expectedStatusCode = expectedStatusCode;
        this.withAuth = withAuth;
    }

    @Parameterized.Parameters(name = "Создание заказа: type={0}, auth={2}, expectedCode={1}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {"valid", 200, true},
                {"valid", 401, false},
                {"empty", 400, true},
                {"invalid", 500, true}
        });
    }

    private Order createOrderByType(String type) {
        switch (type) {
            case "valid":
                return new Order(new ArrayList<>(validIngredients));
            case "empty":
                return new Order(new ArrayList<>());
            case "invalid":
                return new Order(Arrays.asList("invalid_hash_12345"));
            default:
                return new Order(new ArrayList<>());
        }
    }

    @Test
    @DisplayName("Создание заказа с разными условиями")
    public void testCreateOrder() {
        String accessToken = null;

        try {
            if (withAuth) {
                UserRegistrationResult registration = createAndRegisterUser();
                accessToken = registration.accessToken;
            }

            Order order = createOrderByType(ingredientType);

            Response response;
            if (withAuth && accessToken != null) {
                response = orderClient.create(order, accessToken);
            } else {
                response = orderClient.create(order, null);
            }

            response.then()
                    .statusCode(expectedStatusCode);

            if (expectedStatusCode == 200) {
                response.then()
                        .body("success", equalTo(true))
                        .body("order.number", org.hamcrest.Matchers.notNullValue());
            } else if (expectedStatusCode == 400) {
                response.then()
                        .body("success", equalTo(false))
                        .body("message", equalTo("Ingredient ids must be provided"));
            } else if (expectedStatusCode == 401) {
                response.then()
                        .body("success", equalTo(false))
                        .body("message", equalTo("You should be authorised"));
            }
        } finally {
            if (accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }
}