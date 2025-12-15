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
public class UserUpdateTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private User originalUser;
    private User updatedUser;
    private boolean withAuth;
    private String accessToken;
    private boolean userCreated = false;

    public UserUpdateTest(User originalUser, User updatedUser, boolean withAuth) {
        this.originalUser = originalUser;
        this.updatedUser = updatedUser;
        this.withAuth = withAuth;
    }

    @Parameters(name = "Обновление данных: auth={2}")
    public static Collection<Object[]> data() {
        String email1 = RandomStringUtils.randomAlphabetic(10) + "@test.ru";
        String email2 = RandomStringUtils.randomAlphabetic(10) + "@test.ru";

        return Arrays.asList(new Object[][] {
                {
                        new User(email1, "password123", "OriginalName"),
                        new User(email1, "password123", "UpdatedName"),
                        true
                },
                {
                        new User(email1, "password123", "User"),
                        new User(email2, "password123", "User"),
                        true
                },
                {
                        new User(email1, "password123", "User"),
                        new User(email1, "password123", "UpdatedUser"),
                        false
                }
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
    @DisplayName("Изменение данных пользователя")
    public void testUpdateUser() {
        Response createResponse = userClient.create(originalUser);
        accessToken = createResponse.path("accessToken");
        userCreated = true;

        if (withAuth) {
            Response updateResponse = userClient.update(updatedUser, accessToken);

            updateResponse.then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .body("user.email", equalTo(updatedUser.getEmail()))
                    .body("user.name", equalTo(updatedUser.getName()));

            Response getUserResponse = userClient.get(accessToken);
            getUserResponse.then()
                    .statusCode(200)
                    .body("user.email", equalTo(updatedUser.getEmail()))
                    .body("user.name", equalTo(updatedUser.getName()));
        } else {
            Response updateResponse = userClient.update(updatedUser, "");

            updateResponse.then()
                    .statusCode(401)
                    .body("success", equalTo(false))
                    .body("message", equalTo("You should be authorised"));
        }
    }

    @Test
    @DisplayName("Изменение email на уже существующий")
    public void testUpdateToExistingEmail() {
        User firstUser = new User(
                RandomStringUtils.randomAlphabetic(10) + "@test.ru",
                "password123",
                "FirstUser"
        );
        Response firstCreateResponse = userClient.create(firstUser);
        String firstToken = firstCreateResponse.path("accessToken");

        User secondUser = new User(
                RandomStringUtils.randomAlphabetic(10) + "@test.ru",
                "password123",
                "SecondUser"
        );
        Response secondCreateResponse = userClient.create(secondUser);
        String secondToken = secondCreateResponse.path("accessToken");

        User updatedFirstUser = new User(
                secondUser.getEmail(),
                firstUser.getPassword(),
                firstUser.getName()
        );

        Response updateResponse = userClient.update(updatedFirstUser, firstToken);

        updateResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User with such email already exists"));

        Response delete1 = userClient.delete(firstToken);
        Response delete2 = userClient.delete(secondToken);

        if (delete1.statusCode() != 200 || delete2.statusCode() != 200) {
            System.err.println("Предупреждение: один из пользователей не был удалён корректно");
        }
    }
}