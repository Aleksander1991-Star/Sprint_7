import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.CourierModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.CourierClient;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class CourierLoginTest extends BaseApiTest {
    private CourierClient client;
    private CourierModel courier;

    @Before
    public void setUp() {
        client = new CourierClient();
        courier = new CourierModel("login_test_" + System.currentTimeMillis(), "pass123", "Name");
        client.create(courier);
    }

    @After
    public void tearDown() {
        try {
            Response loginResp = client.login(courier);
            if (loginResp.statusCode() == 200) {
                client.delete(loginResp.path("id"));
            }
        } catch (Exception ignored) {}
    }

    @Test
    @DisplayName("Курьер может авторизоваться")
    @Description("Проверка, что курьер может авторизоваться с валидными логином и паролем")
    public void courierCanLogin() {
        Response response = client.login(courier);
        response.then().log().all().statusCode(200).body("id", notNullValue());
    }

    @Test
    @DisplayName("Ошибка при неправильном пароле")
    @Description("Проверка, что система вернет ошибку при неправильном пароле")
    public void loginFailsWithWrongPassword() {
        courier.setPassword("wrong");
        Response response = client.login(courier);
        response.then().log().all().statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при неправильном логине")
    @Description("Проверка, что система вернет ошибку при неправильном логине")
    public void loginFailsWithNonexistentUser() {
        courier.setLogin("nonexistent_" + System.currentTimeMillis());
        Response response = client.login(courier);
        response.then().log().all().statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при незаполнении логина")
    @Description("Проверка, что система вернет ошибку при пустом поле логина")
    public void loginFailsWithoutLogin() {
        courier.setLogin(null);
        Response response = client.login(courier);
        response.then().log().all().statusCode(400).body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при незаполнении пароля")
    @Description("Проверка, что система вернет ошибку при пустом поле пароля")
    public void loginFailsWithoutPassword() {
        courier.setPassword(null);
        Response response = client.login(courier);
        response.then().log().all().statusCode(400).body("message", equalTo("Недостаточно данных для входа"));
    }


}
