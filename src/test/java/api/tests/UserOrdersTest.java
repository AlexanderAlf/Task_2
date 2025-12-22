package api.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class UserOrdersTest extends BaseTest {

    private final boolean withAuth;

    public UserOrdersTest(boolean withAuth) {
        this.withAuth = withAuth;
    }

    @Parameterized.Parameters(name = "Получение заказов пользователя: auth={0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {true},
                {false}
        });
    }

    @Test
    @DisplayName("Получение заказов пользователя")
    public void testGetUserOrders() {
        if (withAuth) {
            // Шаг: Создание и регистрация пользователя
            UserRegistrationResult registration = createAndRegisterUser();
            String accessToken = registration.accessToken;

            try {
                Response ordersResponse = orderClient.getUserOrders(accessToken);

                ordersResponse.then()
                        .statusCode(200)
                        .body("success", equalTo(true));
            } finally {
                deleteUser(accessToken);
            }
        } else {
            Response ordersResponse = orderClient.getUserOrders("");

            ordersResponse.then()
                    .statusCode(401)
                    .body("success", equalTo(false))
                    .body("message", equalTo("You should be authorised"));
        }
    }
}