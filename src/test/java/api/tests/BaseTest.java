package api.tests;

import api.client.OrderClient;
import api.client.UserClient;
import api.models.User;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import org.junit.BeforeClass;

public class BaseTest {

    protected final UserClient userClient = new UserClient();
    protected final OrderClient orderClient = new OrderClient();

    @BeforeClass
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        RestAssured.filters(
                new RequestLoggingFilter(),
                new ResponseLoggingFilter()
        );
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Step("Создание и регистрация пользователя")
    public UserRegistrationResult createAndRegisterUser() {
        User user = User.generateRandomUser();

        Response response = userClient.create(user);
        String accessToken = response.path("accessToken");

        return new UserRegistrationResult(user, accessToken, response);
    }

    @Step("Создание и регистрация пользователя с указанными данными")
    public UserRegistrationResult createAndRegisterUser(User user) {
        Response response = userClient.create(user);
        String accessToken = response.path("accessToken");

        return new UserRegistrationResult(user, accessToken, response);
    }

    @Step("Удаление пользователя")
    public void deleteUser(String accessToken) {
        if (accessToken != null) {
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

    public static class UserRegistrationResult {
        public final User user;
        public final String accessToken;
        public final Response response;

        public UserRegistrationResult(User user, String accessToken, Response response) {
            this.user = user;
            this.accessToken = accessToken;
            this.response = response;
        }
    }
}