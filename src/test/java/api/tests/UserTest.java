package api.tests;

import api.models.User;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.equalTo;

@RunWith(Parameterized.class)
public class UserTest extends BaseTest {

    private final String testCase;

    public UserTest(String testCase) {
        this.testCase = testCase;
    }

    @Parameterized.Parameters(name = "Тест создания пользователя: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {"Успешное создание"},
                {"Создание без email"},
                {"Создание без пароля"}
        });
    }

    @Test
    @DisplayName("Создание пользователя с разными данными")
    public void testCreateUser() {
        String accessToken = null;

        try {
            User testUser;
            switch (testCase) {
                case "Создание без email":
                    testUser = new User("", "password123", "TestUser");
                    break;
                case "Создание без пароля":
                    testUser = new User(User.generateRandomUser().getEmail(), "", "TestUser");
                    break;
                default:
                    testUser = User.generateRandomUser();
                    break;
            }

            Response response = userClient.create(testUser);

            if (testCase.equals("Успешное создание")) {
                response.then()
                        .statusCode(200);

                accessToken = response.path("accessToken");

                response.then()
                        .body("success", equalTo(true))
                        .body("user.email", equalTo(testUser.getEmail()))
                        .body("user.name", equalTo(testUser.getName()));
            } else {
                response.then()
                        .statusCode(403)
                        .body("success", equalTo(false))
                        .body("message", equalTo("Email, password and name are required fields"));
            }
        } finally {
            if (accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }

    @Test
    @DisplayName("Создание уже существующего пользователя")
    public void testCreateExistingUser() {
        UserRegistrationResult firstRegistration = createAndRegisterUser();
        User existingUser = firstRegistration.user;
        String existingUserToken = firstRegistration.accessToken;

        try {
            Response duplicateResponse = userClient.create(existingUser);

            duplicateResponse.then()
                    .statusCode(403)
                    .body("success", equalTo(false))
                    .body("message", equalTo("User already exists"));
        } finally {
            deleteUser(existingUserToken);
        }
    }
}