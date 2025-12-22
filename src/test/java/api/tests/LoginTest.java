package api.tests;

import api.client.AuthClient;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class LoginTest extends BaseTest {

    private final AuthClient authClient = new AuthClient();
    private final String testCase;
    private final boolean shouldCreateUser;

    public LoginTest(String testCase, boolean shouldCreateUser) {
        this.testCase = testCase;
        this.shouldCreateUser = shouldCreateUser;
    }

    @Parameterized.Parameters(name = "Тест авторизации: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {"Успешная авторизация", true},
                {"Неверный email", false},
                {"Неверный пароль", true}
        });
    }

    @Test
    @DisplayName("Авторизация пользователя с разными данными")
    public void testLogin() {
        String accessToken = null;

        try {
            User testUser = User.generateRandomUser();

            if (shouldCreateUser) {
                UserRegistrationResult registration = createAndRegisterUser(testUser);
                accessToken = registration.accessToken;
            }

            User loginUser;
            switch (testCase) {
                case "Неверный email":
                    loginUser = new User("wrong@test.ru", testUser.getPassword(), testUser.getName());
                    break;
                case "Неверный пароль":
                    loginUser = new User(testUser.getEmail(), "wrongpass", testUser.getName());
                    break;
                default:
                    loginUser = testUser;
                    break;
            }

            Response response = authClient.login(loginUser);

            if (testCase.equals("Успешная авторизация")) {
                response.then()
                        .statusCode(200)
                        .body("success", equalTo(true))
                        .body("user.email", equalTo(loginUser.getEmail()))
                        .body("user.name", equalTo(loginUser.getName()));
            } else {
                response.then()
                        .statusCode(401)
                        .body("success", equalTo(false))
                        .body("message", equalTo("email or password are incorrect"));
            }
        } finally {
            if (accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }
}