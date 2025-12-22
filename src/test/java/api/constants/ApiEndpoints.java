// вынес ссылки в константы, чтобы было проще вносить изменения в урлы при их смене

package api.constants;

public class ApiEndpoints {
    public static final String REGISTER_URL = "/api/auth/register";
    public static final String LOGIN_URL = "/api/auth/login";
    public static final String USER_URL = "/api/auth/user";
    public static final String ORDERS_URL = "/api/orders";
    public static final String ALL_ORDERS_URL = "/api/orders/all";
    public static final String INGREDIENTS_URL = "/api/ingredients";
}