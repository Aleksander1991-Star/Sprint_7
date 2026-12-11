package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.CourierModel;
import static io.restassured.RestAssured.given;

public class CourierClient {
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String COURIER_LOGIN_PATH = "/api/v1/courier/login";

    @Step("Создание курьера")
    public Response create(CourierModel courier) {
        return given()
                .log().all()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(COURIER_PATH);
    }
    @Step("Авторизация курьера")
    public Response login(CourierModel courier) {
        return given()
                .log().all()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(COURIER_LOGIN_PATH);
    }

    @Step("Удаление курьера")
    public Response delete(int id) {
        return given()
                .log().all()
                .when()
                .delete(COURIER_PATH + id);
    }
}