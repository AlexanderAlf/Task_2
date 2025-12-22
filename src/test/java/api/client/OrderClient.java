package api.client;

import api.constants.ApiEndpoints;
import api.models.Order;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String ORDER_PATH = ApiEndpoints.ORDERS_URL;
    private static final String INGREDIENTS_PATH = ApiEndpoints.INGREDIENTS_URL;
    private static final String ALL_ORDERS_PATH = ApiEndpoints.ALL_ORDERS_URL;

    @Step("Создание заказа")
    public Response create(Order order, String accessToken) {
        RequestSpecification request = given()
                .header("Content-type", "application/json")
                .body(order);

        if (accessToken != null && !accessToken.isEmpty()) {
            request.header("Authorization", accessToken);
        }

        return request.when().post(ORDER_PATH);
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(ORDER_PATH);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get(INGREDIENTS_PATH);
    }

    @Step("Получение всех заказов")
    public Response getAllOrders() {
        return given()
                .when()
                .get(ALL_ORDERS_PATH);
    }
}