package api.client;

import api.constants.ApiEndpoints;
import api.models.User;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String REGISTER_PATH = ApiEndpoints.REGISTER_URL;
    private static final String USER_PATH = ApiEndpoints.USER_URL;

    @Step("Создание пользователя")
    public Response create(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(REGISTER_PATH);
    }

    @Step("Удаление пользователя")
    public Response delete(String accessToken) {
        return given()
                .header("Authorization", accessToken != null ? accessToken : "")
                .when()
                .delete(USER_PATH);
    }

    @Step("Обновление данных пользователя")
    public Response update(User user, String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken != null ? accessToken : "")
                .body(user)
                .when()
                .patch(USER_PATH);
    }

    @Step("Получение данных пользователя")
    public Response get(String accessToken) {
        return given()
                .header("Authorization", accessToken != null ? accessToken : "")
                .when()
                .get(USER_PATH);
    }
}