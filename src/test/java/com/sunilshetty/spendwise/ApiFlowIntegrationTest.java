package com.sunilshetty.spendwise;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void registeredUserCanManageExpensesBudgetsAndSummary() throws Exception {
        String token = register(uniqueEmail());

        mockMvc.perform(get("/api/v1/budgets/2026-12").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-12"))
                .andExpect(jsonPath("$.amount").value(0));

        setBudget(token, 500.00);
        setBudget(token, 700.00);

        MvcResult created = mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":125.50,"category":"FOOD","spentOn":"2026-12-02","note":"Lunch"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(125.50))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andReturn();
        String expenseId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":40.00,"category":"TRAVEL","spentOn":"2026-11-30"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/expenses").param("month", "2026-12")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(expenseId))
                .andExpect(jsonPath("$[1]").doesNotExist());

        mockMvc.perform(get("/api/v1/expenses/{expenseId}", expenseId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("Lunch"));

        mockMvc.perform(put("/api/v1/expenses/{expenseId}", expenseId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":150.00,"category":"FOOD","spentOn":"2026-12-03","note":"Dinner"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(150.00))
                .andExpect(jsonPath("$.note").value("Dinner"));

        mockMvc.perform(get("/api/v1/summary/2026-12").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget").value(700.00))
                .andExpect(jsonPath("$.spent").value(150.00))
                .andExpect(jsonPath("$.remaining").value(550.00))
                .andExpect(jsonPath("$.expenseCount").value(1));

        mockMvc.perform(delete("/api/v1/expenses/{expenseId}", expenseId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/expenses/{expenseId}", expenseId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Expense was not found."));
    }

    @Test
    void expenseDataIsScopedToTheAuthenticatedUser() throws Exception {
        String ownerToken = register(uniqueEmail());
        String otherToken = register(uniqueEmail());
        MvcResult created = mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":12.00,"category":"FOOD","spentOn":"2026-12-02"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String expenseId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/v1/expenses/{expenseId}", expenseId)
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void returnsProblemDetailsForAuthenticationAndValidationErrors() throws Exception {
        mockMvc.perform(get("/api/v1/expenses"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Authentication is required or the access token is invalid."));

        mockMvc.perform(get("/api/v1/expenses").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));

        String email = uniqueEmail();
        register(email);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("An account with this email already exists."));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"missing@example.com","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Invalid email or password."));

        String token = register(uniqueEmail());
        mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":0,"category":"FOOD","spentOn":"2026-12-02"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("amount must be greater than or equal to 0.01"));

        mockMvc.perform(post("/api/v1/expenses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":10,"category":"INVALID","spentOn":"2026-12-02"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(
                        "Request contains an invalid date, month, category, or JSON value."));

        mockMvc.perform(get("/api/v1/expenses").param("month", "2026-13")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(
                        "Request contains an invalid date, month, category, or JSON value."));

        mockMvc.perform(get("/api/v1/budgets/not-a-month").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Invalid value for 'month'. Use YYYY-MM format."));

        mockMvc.perform(get("/api/v1/expenses/not-a-uuid").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Invalid value for 'expenseId'. Use a valid UUID."));
    }

    private String register(String email) throws Exception {
        MvcResult registration = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        JsonNode body = objectMapper.readTree(registration.getResponse().getContentAsString());
        return body.get("accessToken").asText();
    }

    private void setBudget(String token, double amount) throws Exception {
        mockMvc.perform(put("/api/v1/budgets/2026-12")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":" + amount + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(amount));
    }

    private String uniqueEmail() {
        return UUID.randomUUID() + "@example.com";
    }

    private String registerBody(String email) {
        return "{\"email\":\"" + email + "\",\"password\":\"correct-horse-123\"}";
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
