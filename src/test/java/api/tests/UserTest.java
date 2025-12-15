package api.tests;

import api.client.UserClient;
import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class UserTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private int expectedStatusCode;
    private String accessToken;
    private boolean userCreated = false;

    public UserTest(User user, int expectedStatusCode) {
        this.user = user;
        this.expectedStatusCode = expectedStatusCode;
    }

    @Parameters(name = "Тест создания пользователя: expectedStatus={1}")
    public static Collection<Object[]> data() {
        String uniqueEmail = RandomStringUtils.randomAlphabetic(10) + "@test.ru";

        return Arrays.asList(new Object[][] {
                {new User(uniqueEmail, "password123", "TestUser"), 200},
                {new User("", "password123", "TestUser"), 403},
                {new User(uniqueEmail, "", "TestUser"), 403}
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
    @DisplayName("Создание пользователя с разными данными")
    public void testCreateUser() {
        Response response = userClient.create(user);

        response.then()
                .statusCode(expectedStatusCode);

        if (expectedStatusCode == 200) {
            accessToken = response.path("accessToken");
            userCreated = true;

            response.then()
                    .body("success", equalTo(true))
                    .body("user.email", equalTo(user.getEmail()))
                    .body("user.name", equalTo(user.getName()));
        } else {
            response.then()
                    .body("success", equalTo(false));

            if (user.getEmail() == null || user.getEmail().isEmpty() ||
                    user.getPassword() == null || user.getPassword().isEmpty()) {
                response.then()
                        .body("message", equalTo("Email, password and name are required fields"));
            }
        }
    }

    @Test
    @DisplayName("Создание уже существующего пользователя")
    public void testCreateExistingUser() {
        User existingUser = new User(
                RandomStringUtils.randomAlphabetic(10) + "@test.ru",
                "password123",
                "ExistingUser"
        );

        Response createResponse = userClient.create(existingUser);
        createResponse.then().statusCode(200);

        String existingUserToken = createResponse.path("accessToken");

        Response duplicateResponse = userClient.create(existingUser);

        duplicateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));

        Response deleteResponse = userClient.delete(existingUserToken);
        if (deleteResponse.statusCode() != 200) {
            System.err.println("Предупреждение: не удалось удалить пользователя: " +
                    deleteResponse.body().asString());
        }
    }
}