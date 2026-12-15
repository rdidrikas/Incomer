package com.incomer.budget.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The request bodies have the same fields as the payload in handleCreateTransaction (frontend/src/pages/Home.jsx).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void addTransactionSavesIncome() throws Exception {
        addAndExpectSaved("income", "1200.50", "MAIN_JOB", "March salary", "2026-03-01");
    }

    @Test
    void addTransactionSavesExpense() throws Exception {
        // The description is optional, and the form sends an empty string when it is left blank
        addAndExpectSaved("expense", "25.99", "GROCERIES", "", "2026-03-31");
    }

    private void addAndExpectSaved(String type, String amount, String category, String description, String date) throws Exception {
        String payload = """
                {
                  "id": 0,
                  "userId": 42,
                  "type": "%s",
                  "amount": %s,
                  "category": "%s",
                  "description": "%s",
                  "date": "%s"
                }
                """.formatted(type, amount, category, description, date);

        mockMvc.perform(post("/api/transaction/addTransaction")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.type").value(type))
                .andExpect(jsonPath("$.amount").value(Double.parseDouble(amount)))
                .andExpect(jsonPath("$.category").value(category))
                .andExpect(jsonPath("$.description").value(description))
                .andExpect(jsonPath("$.date").value(date));

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", "42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value(type))
                .andExpect(jsonPath("$[0].amount").value(Double.parseDouble(amount)))
                .andExpect(jsonPath("$[0].category").value(category))
                .andExpect(jsonPath("$[0].description").value(description))
                .andExpect(jsonPath("$[0].date").value(date));
    }
}
