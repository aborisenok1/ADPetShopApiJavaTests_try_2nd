import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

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
    public void testDeleteNoneExistentPet() {
        Response response = given()
                .contentType(ContentType.JSON)
                .header("Accept", "application/json")
                .when()
                .delete(BASE_URL + "/pet/9999");

        String responseBody = response.getBody().asString();

        assertEquals(200, response.getStatusCode(),
                "Код ответа не совпал с ожидаемым. Ответ: " + response.getBody().asString());

        assertEquals("Pet deleted", responseBody, "Текст ошибки не совпал с ожидаемым. Получаем: " + responseBody);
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



}
