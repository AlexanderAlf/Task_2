package api.tests;

import api.client.OrderClient;
import api.client.UserClient;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class UserOrdersTest extends BaseTest {

    private final OrderClient orderClient = new OrderClient();
    private final UserClient userClient = new UserClient();

    private boolean withAuth;
    private String accessToken;
    private boolean userCreated = false;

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

    @After
    public void tearDown() {
        if (accessToken != null && userCreated) {
            try {
                Response deleteResponse = userClient.delete(accessToken);
                if (deleteResponse.statusCode() != 200) {
                    System.err.println("Ошибка при удалении пользователя: " +
                            deleteResponse.body().asString());
                }
            } catch (Exception e) {
                System.err.println("Исключение при удалении пользователя: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("Получение заказов пользователя")
    public void testGetUserOrders() {
        if (withAuth) {
            User user = new User(
                    RandomStringUtils.randomAlphabetic(10) + "@test.ru",
                    "password123",
                    "OrdersUser"
            );

            Response createResponse = userClient.create(user);
            accessToken = createResponse.path("accessToken");
            userCreated = true;

            Response ordersResponse = orderClient.getUserOrders(accessToken);

            ordersResponse.then()
                    .statusCode(200)
                    .body("success", equalTo(true));
        } else {
            Response ordersResponse = orderClient.getUserOrders("");

            ordersResponse.then()
                    .statusCode(401)
                    .body("success", equalTo(false))
                    .body("message", equalTo("You should be authorised"));
        }
    }
}