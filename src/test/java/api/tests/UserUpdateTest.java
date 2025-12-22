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
public class UserUpdateTest extends BaseTest {

    private final boolean withAuth;
    private final String testCase;

    public UserUpdateTest(String testCase, boolean withAuth) {
        this.testCase = testCase;
        this.withAuth = withAuth;
    }

    @Parameterized.Parameters(name = "Обновление данных: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                {"Обновление имени", true},
                {"Обновление email", true},
                {"Без авторизации", false}
        });
    }

    @Test
    @DisplayName("Изменение данных пользователя")
    public void testUpdateUser() {
        UserRegistrationResult registration = createAndRegisterUser();
        User originalUser = registration.user;
        String accessToken = registration.accessToken;

        try {
            User updatedUser;
            switch (testCase) {
                case "Обновление имени":
                    updatedUser = new User(
                            originalUser.getEmail(),
                            originalUser.getPassword(),
                            "UpdatedName"
                    );
                    break;
                case "Обновление email":
                    updatedUser = new User(
                            User.generateRandomUser().getEmail(),
                            originalUser.getPassword(),
                            originalUser.getName()
                    );
                    break;
                default:
                    updatedUser = new User(
                            originalUser.getEmail(),
                            originalUser.getPassword(),
                            "UpdatedName"
                    );
                    break;
            }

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
        } finally {
            deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение email на уже существующий")
    public void testUpdateToExistingEmail() {
        UserRegistrationResult firstRegistration = createAndRegisterUser();
        User firstUser = firstRegistration.user;
        String firstToken = firstRegistration.accessToken;

        UserRegistrationResult secondRegistration = createAndRegisterUser();
        User secondUser = secondRegistration.user;
        String secondToken = secondRegistration.accessToken;

        try {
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
        } finally {
            deleteUser(firstToken);
            deleteUser(secondToken);
        }
    }
}