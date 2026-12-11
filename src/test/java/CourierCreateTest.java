import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.CourierModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.CourierClient;

import static org.hamcrest.CoreMatchers.equalTo;


public class CourierCreateTest extends BaseApiTest {
    private CourierClient client;
    private CourierModel courier;

    @Before
    public void setUp() {
        client = new CourierClient();
        courier = new CourierModel("test_login_" + System.currentTimeMillis(), "pass123", "Name");
    }

    @After
    public void tearDown() {
        try {
            Response loginResp = client.login(courier);
            if (loginResp.statusCode() == 200) {
                int id = loginResp.path("id");
                client.delete(id);
            }
        } catch (Exception ignored) {}
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверка, что курьера можно создать с валидными данными")
    public void canCreateCourier() {
        Response response = client.create(courier);
        response.then().log().all().statusCode(201).body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Проверка, что при попытке создать двух курьеров с одинаковым логином система возвращает ошибку")
    public void cannotCreateDuplicateCourier() {
        client.create(courier);
        Response response = client.create(courier);
        response.then().log().all().statusCode(409).body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Нельзя создать курьера без логина")
    @Description("Проверка, что нельзя создать курьера без обязательного поля логин")
    public void cannotCreateCourierWithoutLogin() {
        courier.setLogin(null);
        Response response = client.create(courier);
        response.then().log().all().statusCode(400).body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Нельзя создать курьера без пароля")
    @Description("Проверка, что нельзя создать курьера без обязательного поля пароль")
    public void cannotCreateCourierWithoutPassword() {
        courier.setPassword(null);
        Response response = client.create(courier);
        response.then().log().all().statusCode(400).body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Можно создать курьера без имени")
    @Description("Проверка, что можно создать курьера без необязательного поля имя")
    public void canCreateCourierWithoutFirstName() {
        courier.setFirstName(null);
        Response response = client.create(courier);
        response.then().log().all().statusCode(201).body("ok", equalTo(true)); //в обсуждении проекта в чате qa-fs-java_study_M6 от наставника получена информация что поле firstName является необазательным,
        // поэтому при оставлении его пустым ожидаю код 201
    }
}



