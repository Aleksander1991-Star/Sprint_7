import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderModel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import steps.OrderClient;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest extends BaseApiTest {

    private final List<String> colors;
    private final OrderClient client = new OrderClient();

    public OrderCreateTest(List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "color = {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][] {
                { List.of("BLACK") },
                { List.of("GREY") },
                { List.of("BLACK", "GREY") },
                { null }
        });
    }

    private OrderModel buildOrder() {
        return new OrderModel(
                "Naruto",
                "Uchiha",
                "Konoha, 142 apt.",
                "Yasenevo",
                "+7 800 355 35 35",
                5,
                "2026-12-12",
                "Saske, come back to Konoha",
                colors
        );
    }

    @Test
    @DisplayName("Создание заказа")
    @Description("Проверка, что можно создать заказ с цветом BLACK или GREY, сразу с двумя цветами или без цвета")
    public void canCreateOrderWithDifferentColors() {
        Response response = client.create(buildOrder());

        response.then().log().all().statusCode(201).body("track", notNullValue());
    }
}