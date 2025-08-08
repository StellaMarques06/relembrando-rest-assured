import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;


public class TesteBasico {

    public String lerJson(String caminhoArquivo) throws IOException {
        return new String(Files.readAllBytes(Paths.get(caminhoArquivo)));
    }

    // Define um método de teste
    @Test
    public void listarReservas() {
        // Configura a URL base para as requisições da API
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        // Configura e executa a requisição GET para o endpoint "/booking/"
        given() // Define as configurações da requisição (headers, parâmetros, etc.)
                .header("Accept", "*/*") //adiciona o header accept
                .when() // Indica o início da execução da requisição
                .get("/booking/") // Especifica o endpoint a ser chamado
                .then() // Define as validações da resposta
                .statusCode(200) // Verifica se o status code da resposta é 200 (OK)
                .log().all();    // Loga no console todos os detalhes da resposta (body, headers, etc.)
    }

    @Test
    public void buscarReservaId() throws IOException {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        // 1. Criar a reserva
        String jsonBody = lerJson("src/test/resources/payloads/reserva.json");

        String response = given()
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .body("booking.firstname", equalTo("Stella"))
                .body("booking.lastname", equalTo("Marques"))
                .body("booking.totalprice", equalTo(111))
                .body("booking.depositpaid", is(true))
                .body("booking.bookingdates.checkin", equalTo("2025-08-08"))
                .body("booking.bookingdates.checkout", equalTo("2025-09-01"))
                .body("booking.additionalneeds", equalTo("Café da manhã e almoço."))
                .extract().asString(); // extrai o JSON da resposta

        // 2. Extrair o bookingid
        JsonPath js = new JsonPath(response);
        int bookingId = js.getInt("bookingid");

        // 3. Buscar a reserva criada e validar
        given()
                .header("Accept", "application/json")
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(200)
                .body("firstname", equalTo("Stella"))
                .body("lastname", equalTo("Marques"))
                .body("totalprice", equalTo(111))
                .body("depositpaid", is(true))
                .body("bookingdates.checkin", equalTo("2025-08-08"))
                .body("bookingdates.checkout", equalTo("2025-09-01"))
                .body("additionalneeds", equalTo("Café da manhã e almoço."))
                .log().all();
    }

    @Test
    public void cadastrarReserva() throws IOException {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";

        String jsonBody = lerJson("src/test/resources/payloads/reserva.json");

        given()
                .header("Content-Type", "application/json")
                .body(jsonBody)
                .when()
                .post("/booking")
                .then()
                .statusCode(200)
                .body("booking.firstname", equalTo("Stella"))
                .body("booking.lastname", equalTo("Marques"))
                .body("booking.totalprice", equalTo(111))
                .body("booking.depositpaid", is(true))
                .body("booking.bookingdates.checkin", equalTo("2025-08-08"))
                .body("booking.bookingdates.checkout", equalTo("2025-09-01"))
                .body("booking.additionalneeds", equalTo("Café da manhã e almoço."))
                .log().all();    // Loga no console todos os detalhes da resposta (body, headers, etc.)
    }
}
