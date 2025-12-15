package api.tests;

import api.client.AuthClient;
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
public class LoginTest extends BaseTest {

    private final AuthClient authClient = new AuthClient();
    private final UserClient userClient = new UserClient();

    private User user;
    private int expectedStatusCode;
    private boolean shouldCreateUser;
    private String accessToken;
    private boolean userCreated = false;

    public LoginTest(User user, int expectedStatusCode, boolean shouldCreateUser) {
        this.user = user;
        this.expectedStatusCode = expectedStatusCode;
        this.shouldCreateUser = shouldCreateUser;
    }

    @Parameterized.Parameters(name = "Тест авторизации: expectedStatus={1}")
    public static Collection<Object[]> data() {
        String uniqueEmail = RandomStringUtils.randomAlphabetic(10) + "@test.ru";
        String password = "password123";

        return Arrays.asList(new Object[][] {
                {new User(uniqueEmail, password, "ValidUser"), 200, true},
                {new User("wrong@test.ru", password, "User"), 401, false},
                {new User(uniqueEmail, "wrongpass", "User"), 401, true}
        });
    }

    @After
    public void tearDown() {
        if (accessToken != null && userCreated) {
            try {
                Response deleteResponse = userClient.delete(accessToken);
                if (deleteResponse.statusCode() != 200) {
                    System.err.println("Ошибка при удалении пользователя в tearDown: " +
                            deleteResponse.body().asString());
                }
            } catch (Exception e) {
                System.err.println("Исключение при удалении пользователя: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("Авторизация пользователя с разными данными")
    public void testLogin() {
        if (shouldCreateUser) {
            Response createResponse = userClient.create(user);

            if (createResponse.statusCode() == 200) {
                accessToken = createResponse.path("accessToken");
                userCreated = true;
            }
        }

        Response response = authClient.login(user);

        response.then()
                .statusCode(expectedStatusCode);

        if (expectedStatusCode == 200) {
            response.then()
                    .body("success", equalTo(true))
                    .body("user.email", equalTo(user.getEmail()))
                    .body("user.name", equalTo(user.getName()));
        } else {
            response.then()
                    .body("success", equalTo(false))
                    .body("message", equalTo("email or password are incorrect"));
        }
    }
}