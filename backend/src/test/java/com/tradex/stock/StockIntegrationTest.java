package com.tradex.stock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class StockIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StockRepository stockRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        stockRepository.findBySymbolIgnoreCase("TCS").ifPresent(stockRepository::delete);
    }

    @Test
    void publicCanFetchActiveStocksWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/stocks"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateFetchAndHaltStock() throws Exception {
        String createJson = """
                {
                  "symbol": "tcs",
                  "companyName": "Tata Consultancy Services",
                  "sector": "IT Services",
                  "tickSize": 0.05
                }
                """;

        // 1. Create stock -> 201 Created (symbol auto-normalized to TCS)
        mockMvc.perform(post("/api/v1/stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("TCS"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        // 2. Duplicate symbol -> 409 Conflict
        mockMvc.perform(post("/api/v1/stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("STOCK_ALREADY_EXISTS"));

        // 3. Fetch by symbol (case-insensitive) -> 200 OK
        mockMvc.perform(get("/api/v1/stocks/tcs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("TCS"));

        // 4. Halt stock -> 200 OK
        String haltJson = """
                {"status": "HALTED"}
                """;
        mockMvc.perform(patch("/api/v1/stocks/TCS/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(haltJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("HALTED"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserCannotCreateStock() throws Exception {
        String createJson = """
                {
                  "symbol": "TCS",
                  "companyName": "Tata Consultancy Services",
                  "sector": "IT Services",
                  "tickSize": 0.05
                }
                """;

        mockMvc.perform(post("/api/v1/stocks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownSymbolReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/stocks/UNKNOWN999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STOCK_NOT_FOUND"));
    }
}