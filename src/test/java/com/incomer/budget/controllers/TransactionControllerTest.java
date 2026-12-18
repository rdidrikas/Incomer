package com.incomer.budget.controllers;

import com.jayway.jsonpath.JsonPath;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static com.incomer.budget.security.TestLogins.loggedInAs;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The request bodies have the same fields as the payload in handleCreateTransaction (frontend/src/pages/Home.jsx).
 */
@SpringBootTest
@Transactional
class TransactionControllerTest {

    private static final long USER_ID = 42;
    private static final long OTHER_USER_ID = 43;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    // Every request is sent logged in as USER_ID and with a CSRF token, unless the test adds another login
    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/").with(loggedInAs(USER_ID)).with(csrf()))
                .build();
    }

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
                .andExpect(jsonPath("$.errorCode").value(errorCode))
                .andExpect(jsonPath("$.message").value(noInternals()));

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getTransactionsListsBothTypesWithTheNewestFirst() throws Exception {
        int income = addAndGetId("income", "GIFT", "2026-03-01");
        int expense = addAndGetId("expense", "TRAVEL", "2026-03-31");
        int olderExpense = addAndGetId("expense", "GROCERIES", "2026-02-01");

        mockMvc.perform(get("/api/transaction/getTransactions"))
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

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(jsonPath("$[*].id", contains(otherId)))
                .andExpect(jsonPath("$[*].type", contains(otherType)));
    }

    @Test
    void getTransactionsListsOnlyTheLoggedInUsersTransactions() throws Exception {
        addAndGetId("expense", "GROCERIES", "2026-03-01");

        mockMvc.perform(get("/api/transaction/getTransactions").with(loggedInAs(OTHER_USER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void addTransactionIgnoresAUserIdInTheBody() throws Exception {
        postTransaction("""
                {"userId": %d, "type": "expense", "amount": 10.00, "category": "GROCERIES", "date": "2026-03-01"}
                """.formatted(OTHER_USER_ID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(USER_ID));

        mockMvc.perform(get("/api/transaction/getTransactions").with(loggedInAs(OTHER_USER_ID)))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void deleteTransactionReturnsNotFoundForAnotherUsersTransaction() throws Exception {
        int id = addAndGetId("expense", "GROCERIES", "2026-03-01");

        mockMvc.perform(delete("/api/transaction/{id}", id).with(loggedInAs(OTHER_USER_ID)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(4045));

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(jsonPath("$[*].id", contains(id)));
    }

    @Test
    void deleteTransactionReturnsNotFoundForAnUnknownId() throws Exception {
        mockMvc.perform(delete("/api/transaction/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(4045));
    }

    @ParameterizedTest
    @CsvSource({
            "type,     Type is required",
            "amount,   Amount is required",
            "category, Category is required",
            "date,     Date is required",
    })
    void addTransactionNamesAMissingField(String field, String message) throws Exception {
        String payload = """
                {"type": "expense", "amount": 10.00, "category": "GROCERIES", "date": "2026-03-01"}
                """.replace("\"" + field + "\"", "\"ignored\"");

        postTransaction(payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1008))
                .andExpect(jsonPath("$.message").value(message));
    }

    @Test
    void addTransactionRejectsABlankType() throws Exception {
        add(" ", "10.00", "GROCERIES", "", "2026-03-01")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1008))
                .andExpect(jsonPath("$.message").value("Type is required"));
    }

    @Test
    void addTransactionRejectsAFutureDate() throws Exception {
        add("expense", "10.00", "GROCERIES", "", "2999-01-01")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(1008))
                .andExpect(jsonPath("$.message").value("Transaction date cannot be in the future."));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"type\": ",
            "not json",
            "{\"type\": \"expense\", \"amount\": \"ten\", \"category\": \"GROCERIES\", \"date\": \"2026-03-01\"}",
            "{\"type\": \"expense\", \"amount\": 10, \"category\": \"GROCERIES\", \"date\": \"01/03/2026\"}",
    })
    void addTransactionRejectsABodyThatCannotBeRead(String payload) throws Exception {
        postTransaction(payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(4003))
                .andExpect(jsonPath("$.message").value(noInternals()));
    }

    @Test
    void addTransactionRejectsAMissingBody() throws Exception {
        mockMvc.perform(post("/api/transaction/addTransaction").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(4003));
    }

    @Test
    void deleteTransactionRejectsAnIdThatIsNotANumber() throws Exception {
        mockMvc.perform(delete("/api/transaction/{id}", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(4004))
                .andExpect(jsonPath("$.message").value("Parameter 'id' has an invalid value"));
    }

    @ParameterizedTest
    @CsvSource({"/api/transaction/previewCsv", "/api/transaction/uploadCsv"})
    void csvEndpointsExplainAFileThatIsNotASebExport(String url) throws Exception {
        String csv = """
                Account statement
                Date;Amount;Payee
                2026-03-01;10.00;Shop
                """;

        expectUnreadableCsv(sendCsv(url, csv));
    }

    @ParameterizedTest
    @CsvSource({"/api/transaction/previewCsv", "/api/transaction/uploadCsv"})
    void csvEndpointsExplainARowWithAnInvalidValue(String url) throws Exception {
        String csv = """
                Sąskaitos išrašas
                DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
                2025-01-15;12,50;Šakotis;Testinis pirkinys;D;
                15.01.2025;12,50;Šakotis;Testinis pirkinys;D;
                """;

        expectUnreadableCsv(sendCsv(url, csv));

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void uploadCsvNamesAMissingFile() throws Exception {
        mockMvc.perform(multipart("/api/transaction/uploadCsv"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(4004))
                .andExpect(jsonPath("$.message").value("Required file 'file' is missing"));
    }

    private void expectUnreadableCsv(ResultActions result) throws Exception {
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(4005))
                .andExpect(jsonPath("$.message").value(containsString("SEB")))
                .andExpect(jsonPath("$.message").value(noInternals()))
                // Commons CSV and java.time put these words in their exception messages
                .andExpect(jsonPath("$.message").value(not(containsString("Mapping"))))
                .andExpect(jsonPath("$.message").value(not(containsString("could not be parsed"))));
    }

    private ResultActions sendCsv(String url, String csv) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "statement.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
        return mockMvc.perform(multipart(url).file(file));
    }

    // Java class and package names in a message show that exception text leaked out
    private static Matcher<String> noInternals() {
        return allOf(not(containsString("java.")), not(containsString("com.incomer")), not(containsString("Exception")));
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
                  "type": "%s",
                  "amount": %s,
                  "category": "%s",
                  "description": "%s",
                  "date": "%s"
                }
                """.formatted(type, amount, category, description, date);

        return postTransaction(payload);
    }

    private ResultActions postTransaction(String payload) throws Exception {
        return mockMvc.perform(post("/api/transaction/addTransaction")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));
    }

    private void addAndExpectSaved(String type, String amount, String category, String description, String date) throws Exception {
        add(type, amount, category, description, date)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.userId").value(USER_ID))
                .andExpect(jsonPath("$.type").value(type))
                .andExpect(jsonPath("$.amount").value(Double.parseDouble(amount)))
                .andExpect(jsonPath("$.category").value(category))
                .andExpect(jsonPath("$.description").value(description))
                .andExpect(jsonPath("$.date").value(date));

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value(type))
                .andExpect(jsonPath("$[0].amount").value(Double.parseDouble(amount)))
                .andExpect(jsonPath("$[0].category").value(category))
                .andExpect(jsonPath("$[0].description").value(description))
                .andExpect(jsonPath("$[0].date").value(date));
    }
}
