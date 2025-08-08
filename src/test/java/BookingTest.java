import io.restassured.RestAssured;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class BookingTest {

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        RestAssured.config = RestAssuredConfig.config()
                .encoderConfig(EncoderConfig.encoderConfig()
                        .defaultContentCharset("UTF-8")
                        .encodeContentTypeAs("application/json", io.restassured.http.ContentType.JSON));
    }

    public String lerJson(String caminhoArquivo) throws IOException {
        return new String(Files.readAllBytes(Paths.get(caminhoArquivo)), "UTF-8");
    }

    @Tag("Busca")
    @Test
    public void listarReservas() {
        given()
                .header("Accept", "*/*")
                .when()
                .get("/booking/")
                .then()
                .statusCode(200)
                .log().all();
    }

    @Tag("Busca")
    @Test
    public void buscarReservaId() throws IOException {
        String jsonBody = lerJson("src/test/resources/payloads/reserva.json");

        // Obter token
        String token = given()
                .contentType("application/json")
                .body("{\"username\":\"admin\",\"password\":\"password123\"}")
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .extract()
                .path("token");

        // Criar reserva com token
        String response = given()
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Cookie", "token=" + token)
                .body(jsonBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .log().all()
                .extract().asString();

        int bookingId = new JsonPath(response).getInt("bookingid");
        System.out.println("Booking ID criado: " + bookingId);

        // Buscar reserva criada
        given()
                .header("Accept", "application/json")
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .log().all()
                .body("firstname", equalTo("Stella"))
                .body("lastname", equalTo("Marques"))
                .body("totalprice", equalTo(111))
                .body("depositpaid", is(true))
                .body("bookingdates.checkin", equalTo("2025-08-08"))
                .body("bookingdates.checkout", equalTo("2025-09-01"))
                .body("additionalneeds", equalTo("Café da manhã e almoço."));
    }

    @Tag("Cadastro")
    @Test
    public void cadastrarReserva() throws IOException {
        String jsonBody = lerJson("src/test/resources/payloads/reserva.json");

        given()
                .header("Content-Type", "application/json; charset=UTF-8")
                .body(jsonBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .log().all()
                .body("booking.firstname", equalTo("Stella"))
                .body("booking.lastname", equalTo("Marques"))
                .body("booking.totalprice", equalTo(111))
                .body("booking.depositpaid", is(true))
                .body("booking.bookingdates.checkin", equalTo("2025-08-08"))
                .body("booking.bookingdates.checkout", equalTo("2025-09-01"))
                .body("booking.additionalneeds", equalTo("Café da manhã e almoço."));
    }
}
