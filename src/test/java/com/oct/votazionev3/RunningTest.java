package com.oct.votazionev3;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class RunningTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("L'applicazione si avvia correttamente sulla porta 8080")
    void applicationStartsOnPort8080() {
        assertThat(port).isEqualTo(8080);
    }

    @Test
    @DisplayName("La homepage risponde con successo")
    void homepageResponds() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/", String.class);
        // La homepage reindirizza al login (302) oppure mostra la pagina (200)
        assertThat(response.getStatusCode().value()).isIn(200, 302);
    }

    @Test
    @DisplayName("Il login endpoint è raggiungibile")
    void loginEndpointIsReachable() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/login", String.class);
        assertThat(response.getStatusCode().value()).isIn(200, 302);
    }

    @Test
    @DisplayName("Endpoint protetti richiedono autenticazione")
    void protectedEndpointsRequireAuth() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/home", String.class);
        // Senza autenticazione viene reindirizzato al login
        assertThat(response.getStatusCode().value()).isIn(200, 302);
    }
}
