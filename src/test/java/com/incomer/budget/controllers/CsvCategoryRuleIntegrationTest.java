package com.incomer.budget.controllers;

import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import com.incomer.budget.repositories.transactions.ExpenseRepository;
import com.incomer.budget.repositories.transactions.IncomeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CsvCategoryRuleIntegrationTest {

    // Not used by any other test, because all tests share one database
    private static final long USER_ID = 29_001L;

    private static final String CSV = """
            Sąskaitos išrašas
            DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
            2025-01-15;12,50;Šakotis;Testinis pirkinys;D;
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRuleRepository ruleRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    @AfterEach
    void deleteTestData() {
        ruleRepository.deleteAll(ruleRepository.findByUserId(USER_ID));
        expenseRepository.deleteAll(expenseRepository.findByUserId(USER_ID));
        incomeRepository.deleteAll(incomeRepository.findByUserId(USER_ID));
    }

    @Test
    void savedRuleAppliesToPreviewAndImport() throws Exception {
        sendCsv("/api/transaction/previewCsv")
                .andExpect(jsonPath("$[0].trDto.category").value("MISCELLANEOUS"))
                .andExpect(jsonPath("$[0].isUncategorized").value(true));

        saveRule("GROCERIES", "EXPENSE");

        sendCsv("/api/transaction/previewCsv")
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].trDto.category").value("GROCERIES"))
                .andExpect(jsonPath("$[0].isUncategorized").value(false));

        sendCsv("/api/transaction/uploadCsv");

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("expense"))
                .andExpect(jsonPath("$[0].category").value("GROCERIES"));
    }

    @Test
    void savingARuleAgainChangesTheCategoryOfLaterImports() throws Exception {
        saveRule("MISCELLANEOUS", "EXPENSE");
        saveRule("GIFT", "INCOME");
        saveRule("GROCERIES", "EXPENSE");

        sendCsv("/api/transaction/previewCsv")
                .andExpect(jsonPath("$[0].trDto.category").value("GROCERIES"))
                .andExpect(jsonPath("$[0].isUncategorized").value(false));
    }

    @Test
    void oneShortenedKeywordCoversEveryBranchOfAMerchant() throws Exception {
        String csv = """
                Sąskaitos išrašas
                DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
                2025-01-15;12,50;IKI VILNIUS;Testinis pirkinys;D;
                2025-01-16;8,20;IKI KAUNAS;Testinis pirkinys;D;
                """;
        saveRule("IKI", "GROCERIES", "EXPENSE");

        sendCsv("/api/transaction/previewCsv", csv)
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].trDto.category", everyItem(is("GROCERIES"))))
                .andExpect(jsonPath("$[*].isUncategorized", everyItem(is(false))));
    }

    @Test
    void importsWithTheDefaultCategoryWhenNoRuleWasSaved() throws Exception {
        sendCsv("/api/transaction/uploadCsv");

        mockMvc.perform(get("/api/transaction/getTransactions").param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category").value("MISCELLANEOUS"));
    }

    private void saveRule(String category, String type) throws Exception {
        saveRule("Šakotis", category, type);
    }

    private void saveRule(String keyword, String category, String type) throws Exception {
        String body = """
                [{"userId": %d, "keyword": "%s", "category": "%s", "type": "%s"}]
                """.formatted(USER_ID, keyword, category, type);
        mockMvc.perform(post("/api/categories/rules/batch").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    private ResultActions sendCsv(String url) throws Exception {
        return sendCsv(url, CSV);
    }

    private ResultActions sendCsv(String url, String csv) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "seb.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
        return mockMvc.perform(multipart(url).file(file).param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk());
    }
}
