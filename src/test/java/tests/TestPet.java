package tests;

import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Pet;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

public class TestPet {

    private static final String BASE_URL = "https://petstore.swagger.rv-school.ru/api/v3";

    // Заведомо отсутствующий ID: вынесен в константу и не пересекается
    // с типичными тестовыми данными (1, 9999 и т.п.)
    private static final long NON_EXISTENT_PET_ID = 999_999_999L;

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = System.getProperty(
                "petstore.base.url",
                "https://petstore.swagger.rv-school.ru/api/v3"
        );
        // Логи запроса/ответа печатаются только при падении проверки
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Feature("Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Alex Alex")
    public void testDeleteNoneExistentPet() {
        Response response = step("Отправить DELETE запрос на удаление несуществующего Pet", () ->
                given()
                        .contentType(ContentType.JSON)
                        .header("Accept", "application/json")
                        .when()
                        .delete(BASE_URL + "/pet/9999"));

        String responseBody = response.getBody().asString();

        step("Проверить, что статус-код ответа == 200", () ->
                assertEquals(200, response.getStatusCode(),
                        "Код ответа не совпал с ожидаемым. Ответ: " + response.getBody().asString())
        );

        step("Проверить, что текст ответа 'Pet deleted'", () ->
                assertEquals("Pet deleted", responseBody, "Текст ошибки не совпал с ожидаемым. Получаем: " + responseBody)
        );
    }

    @Test
    @DisplayName("DELETE несуществующего питомца возвращает 200 и 'Pet deleted'")
    void deleteNonExistentPet() {
        given()
                .accept(ContentType.JSON)
                .when()
                .delete("/pet/{petId}", NON_EXISTENT_PET_ID)
                .then()
                .log().ifValidationFails()
                .statusCode(200)
                .body(equalTo("Pet deleted"));
    }

    @Test
    @Feature("Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Alex Alex")
    public void testUpdateNonExistentPet() {
        Pet pet = new Pet();
        pet.setId(9999);
        pet.setName("Non-existent Pet");
        pet.setStatus("available");

        Response response = step("Отправить PUT запрос на обновление несуществующего Pet", () ->
                given()
                        .log().all()          // печатает запрос в консоль
                        .contentType(ContentType.JSON)
                        .header("Accept", "application/json")
                        .body(pet)
                        .when()
                        .put(BASE_URL + "/pet"));

        String responseBody = response.getBody().asString();

        step("Проверить, что статус-код ответа == 404", () ->
                assertEquals(404, response.getStatusCode(),
                        "Код ответа не совпал с ожидаемым. Ответ: " + response.getBody().asString())
        );

        step("Проверить, что текст ответа 'Pet not found'", () ->
                assertEquals("Pet not found", responseBody, "Текст ошибки не совпал с ожидаемым. Получаем: " + responseBody)
        );


        //{"id": 9999, "name": "Non-existent Pet", "status": "available"}
    }


    @ParameterizedTest(name = "Добавление питомца со статусом: {2}")
    @CsvSource({
            "200, Kiwi, available",
            "201, Buddy, pending",
            "202, Garfield, sold",
    })
    @Feature("Pet")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Alex Alex")
    public void testAddNewPet(int id, String name, String status) {
        Pet pet = new Pet();
        pet.setId(id);
        pet.setName(name);
        pet.setStatus(status);

        Response response = step("Отправить POST запрос на добавление питомца", () ->
                given()
                        .log().all()          // печатает запрос в консоль
                        .contentType(ContentType.JSON)
                        .header("Accept", "application/json")
                        .body(pet)
                        .when()
                        .post(BASE_URL + "/pet"));

        String responseBody = response.getBody().asString();

        step("Проверить, что статус-код ответа == 200", () ->
                assertEquals(200, response.getStatusCode(),
                        "Код ответа не совпал с ожидаемым. Ответ: " + response.getBody().asString())
        );

        step("Проверка параметров созданного питомца", () -> {
                    Pet createdPet = response.as(Pet.class);
                    assertEquals(pet.getId(), createdPet.getId(), "id питомца не совпадает с ожидаемым");
                    assertEquals(pet.getName(), createdPet.getName(), "имя питомца не совпадает с ожидаемым");
                    assertEquals(pet.getStatus(), createdPet.getStatus(), "статус питомца не совпадает с ожидаемым");
                }
        );
    }
}
