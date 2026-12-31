
package supportiq_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TicketIntegrationTest {

    @Autowired
    private RestTestClient restTestClient;

    // Test 1: Customer creates a ticket
    @Test
    void createTicketIntegrationTest() {

        restTestClient.post()
                .uri("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers ->
                        headers.setBasicAuth("customer", "customer123"))
                .body("""
                        {
                            "customerName": "IntegrationTestCustomer",
                            "issue": "Testing integration",
                            "priority": "High"
                        }
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.customerName").isEqualTo("IntegrationTestCustomer")
                .jsonPath("$.issue").isEqualTo("Testing integration");
    }

    // Test 2: Agent retrieves all tickets
    @Test
    void getAllTicketsIntegrationTest() {

        restTestClient.get()
                .uri("/api/tickets")
                .headers(headers ->
                        headers.setBasicAuth("agent", "agent123"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray();
    }

    // Test 3: Unauthorized user cannot retrieve tickets
    @Test
    void unauthorizedUserCannotGetTicketsTest() {

        restTestClient.get()
                .uri("/api/tickets")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
