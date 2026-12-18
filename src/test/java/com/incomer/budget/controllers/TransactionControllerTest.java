package com.incomer.budget.controllers;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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

    @ParameterizedTest
    @CsvSource({"Income, gift, income, GIFT", "EXPENSE, Going_Out, expense, GOING_OUT"})
    void addTransactionAcceptsAnyLetterCase(String type, String category, String savedType, String savedCategory) throws Exception {
        add(type, "10.00", category, "", "2026-03-01")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value(savedType))
                .andExpect(jsonPath("$.category").value(savedCategory));
    }

    @ParameterizedTest
    @CsvSource({
            "expnse,  GROCERIES, 4001",
            "expnse,  MAIN_JOB,  4001", // Used to be saved as income
            "income,  GROCERIES, 4002",
            "expense, MAIN_JOB,  4002",
            "expense, GROCERY,   4002",
    })
    void addTransactionRejectsAnUnknownTypeOrCategory(String type, String category, int errorCode) throws Exception {
        add(type, "10.00", category, "", "2026-03-01")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(errorCode));

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", "42"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getTransactionsListsBothTypesWithTheNewestFirst() throws Exception {
        int income = addAndGetId("income", "GIFT", "2026-03-01");
        int expense = addAndGetId("expense", "TRAVEL", "2026-03-31");
        int olderExpense = addAndGetId("expense", "GROCERIES", "2026-02-01");

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", "42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(expense, income, olderExpense)))
                .andExpect(jsonPath("$[*].type", contains("expense", "income", "expense")));
    }

    @ParameterizedTest
    @CsvSource({"income, GIFT, expense, TRAVEL", "expense, TRAVEL, income, GIFT"})
    void deleteTransactionNeedsOnlyTheIdAndKeepsTheOtherType(String type, String category, String otherType, String otherCategory) throws Exception {
        int id = addAndGetId(type, category, "2026-03-01");
        int otherId = addAndGetId(otherType, otherCategory, "2026-03-01");

        mockMvc.perform(delete("/api/transaction/{id}", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", "42"))
                .andExpect(jsonPath("$[*].id", contains(otherId)))
                .andExpect(jsonPath("$[*].type", contains(otherType)));
    }

    @Test
    void deleteTransactionReturnsNotFoundForAnUnknownId() throws Exception {
        mockMvc.perform(delete("/api/transaction/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(4045));
    }

    private int addAndGetId(String type, String category, String date) throws Exception {
        String response = add(type, "10.00", category, "", date)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions add(String type, String amount, String category, String description, String date) throws Exception {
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

        return mockMvc.perform(post("/api/transaction/addTransaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));
    }

    private void addAndExpectSaved(String type, String amount, String category, String description, String date) throws Exception {
        add(type, amount, category, description, date)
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
