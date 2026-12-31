package supportiq_api;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import supportiq_api.dto.TicketResponseDTO;
import supportiq_api.service.TicketService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    @Test
    void getTicketsShouldReturnTicketDetails() throws Exception {

        TicketResponseDTO ticket = new TicketResponseDTO(
                101,
                "Alice",
                "Login issue",
                "High",
                "Open"
        );

        when(ticketService.getAllTickets())
                .thenReturn(List.of(ticket));

        mockMvc.perform(get("/api/tickets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ticketId").value(101))
                .andExpect(jsonPath("$[0].customerName").value("Alice"))
                .andExpect(jsonPath("$[0].issue").value("Login issue"))
                .andExpect(jsonPath("$[0].priority").value("High"))
                .andExpect(jsonPath("$[0].status").value("Open"));
    }
    @Test
    void getTicketShouldReturn404WhenTicketNotFound() throws Exception {

        when(ticketService.getTicketById(999))
                .thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/tickets/999"))
                .andExpect(status().isNotFound());
    }
}