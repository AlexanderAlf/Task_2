package api.client;

import api.constants.ApiEndpoints;
import api.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class AuthClient {

    private static final String LOGIN_PATH = ApiEndpoints.LOGIN_URL;

    @Step("Авторизация пользователя")
    public Response login(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(LOGIN_PATH);
    }
}