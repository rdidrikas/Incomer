package com.incomer.budget.controllers;

import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import com.incomer.budget.repositories.transactions.TransactionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static com.incomer.budget.security.TestLogins.loggedInAs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CsvCategoryRuleIntegrationTest {

    // Not used by any other test, because all tests share one database
    private static final long USER_ID = 29_001L;
    private static final long OTHER_USER_ID = 29_002L;

    private static final String CSV = """
            Sąskaitos išrašas
            DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
            2025-01-15;12,50;Šakotis;Testinis pirkinys;D;
            """;

    // Invented rows for every kind of cell the import handles. The dates go down, so the saved order is the file order
    private static final String VARIED_CSV = """
            "Sąskaitos išrašas";"2025-01-01 - 2025-01-31";
            "DOK NR.";"DATA";"VALIUTA";"SUMA";"MOKĖTOJO ARBA GAVĖJO PAVADINIMAS";"MOKĖJIMO PASKIRTIS";"DEBETAS/KREDITAS";
            1;2025-01-20;EUR;12,50;Pavyzdys Vilnius;Pirkinys kortele, kvitas 123;D;
            2;2025-01-19;EUR;1200,00;Išgalvota įmonė;Atlyginimas;K;
            3;2025-01-18;EUR;8,20;Nežinoma parduotuvė;;d;
            4;2025-01-17;EUR;3;;Pavyzdys automatas, 45;D;
            5;2025-01-16;EUR;0,99;;;D;

            6;2025-01-15;EUR;5,05;"Taupyklė ""Centras""; filialas";"Grąžinimas; dalis, likutis";K;
            7;2025-01-14;EUR;4,40;Pavyzdys kavinė;Pietūs;D;
            8;2025-01-13;EUR;7,00; Erdvė ; ;K;
            9;2025-01-12;EUR;6,30;Išgalvotas kioskas;,;D;
            """;

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private CategoryRuleRepository ruleRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // Every request is sent logged in as USER_ID and with a CSRF token, unless the test adds another login
    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/").with(loggedInAs(USER_ID)).with(csrf()))
                .build();
    }

    @AfterEach
    void deleteTestData() {
        ruleRepository.deleteAll(ruleRepository.findByUserId(USER_ID));
        ruleRepository.deleteAll(ruleRepository.findByUserId(OTHER_USER_ID));
        transactionRepository.deleteAll(transactionRepository.findByUserIdOrderByDateDescIdAsc(USER_ID));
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

        mockMvc.perform(get("/api/transaction/getTransactions"))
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

        mockMvc.perform(get("/api/transaction/getTransactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].category").value("MISCELLANEOUS"));
    }

    @Test
    void previewReturnsEveryKindOfRow() throws Exception {
        saveRulesForVariedCsv();

        sendCsv("/api/transaction/previewCsv", VARIED_CSV)
                .andExpect(content().json("""
                        [
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 12.50, "category": "GROCERIES",
                                     "description": "Pirkinys kortele", "date": "2025-01-20"},
                           "isUncategorized": false, "rawKeyword": "Pavyzdys Vilnius"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "income", "amount": 1200.00, "category": "OTHER",
                                     "description": "Atlyginimas", "date": "2025-01-19"},
                           "isUncategorized": true, "rawKeyword": "Išgalvota įmonė"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 8.20, "category": "MISCELLANEOUS",
                                     "description": "Nežinoma parduotuvė", "date": "2025-01-18"},
                           "isUncategorized": true, "rawKeyword": "Nežinoma parduotuvė"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 3, "category": "GROCERIES",
                                     "description": "Pavyzdys automatas", "date": "2025-01-17"},
                           "isUncategorized": false, "rawKeyword": "Pavyzdys automatas"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 0.99, "category": "MISCELLANEOUS",
                                     "description": "", "date": "2025-01-16"},
                           "isUncategorized": true, "rawKeyword": ""},
                          {"trDto": {"id": 0, "userId": 29001, "type": "income", "amount": 5.05, "category": "OTHER",
                                     "description": "Grąžinimas; dalis", "date": "2025-01-15"},
                           "isUncategorized": false, "rawKeyword": "Taupyklė \\"Centras\\"; filialas"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 4.40, "category": "MISCELLANEOUS",
                                     "description": "Pietūs", "date": "2025-01-14"},
                           "isUncategorized": false, "rawKeyword": "Pavyzdys kavinė"},
                          {"trDto": {"id": 0, "userId": 29001, "type": "income", "amount": 7.00, "category": "OTHER",
                                     "description": " Erdvė ", "date": "2025-01-13"},
                           "isUncategorized": true, "rawKeyword": " Erdvė "},
                          {"trDto": {"id": 0, "userId": 29001, "type": "expense", "amount": 6.30, "category": "MISCELLANEOUS",
                                     "description": "Išgalvotas kioskas", "date": "2025-01-12"},
                           "isUncategorized": true, "rawKeyword": "Išgalvotas kioskas"}
                        ]
                        """, JsonCompareMode.STRICT));

        assertThat(transactionRepository.findByUserIdOrderByDateDescIdAsc(USER_ID)).isEmpty();
    }

    @Test
    void uploadSavesEveryKindOfRow() throws Exception {
        saveRulesForVariedCsv();

        sendCsv("/api/transaction/uploadCsv", VARIED_CSV)
                .andExpect(content().json("""
                        {"message": "File processed successfully"}
                        """, JsonCompareMode.STRICT));

        assertThat(transactionRepository.findByUserIdOrderByDateDescIdAsc(USER_ID))
                .extracting(saved -> "%s %s %s %s [%s]".formatted(
                        saved.getDate(), saved.getType(), saved.getAmount(), saved.getCategory(), saved.getDescription()))
                .containsExactly(
                        "2025-01-20 EXPENSE 12.50 GROCERIES [Pirkinys kortele]",
                        "2025-01-19 INCOME 1200.00 OTHER [Atlyginimas]",
                        "2025-01-18 EXPENSE 8.20 MISCELLANEOUS [Nežinoma parduotuvė]",
                        "2025-01-17 EXPENSE 3.00 GROCERIES [Pavyzdys automatas]",
                        "2025-01-16 EXPENSE 0.99 MISCELLANEOUS []",
                        "2025-01-15 INCOME 5.05 OTHER [Grąžinimas; dalis]",
                        "2025-01-14 EXPENSE 4.40 MISCELLANEOUS [Pietūs]",
                        "2025-01-13 INCOME 7.00 OTHER [ Erdvė ]",
                        "2025-01-12 EXPENSE 6.30 MISCELLANEOUS [Išgalvotas kioskas]");
    }

    @Test
    void ruleTypeAndCategoryAreAcceptedInAnyLetterCase() throws Exception {
        saveRule("groceries", "Expense");

        sendCsv("/api/transaction/previewCsv")
                .andExpect(jsonPath("$[0].trDto.category").value("GROCERIES"))
                .andExpect(jsonPath("$[0].isUncategorized").value(false));
    }

    @Test
    void rulesOfAnotherUserDoNotApply() throws Exception {
        String body = """
                [{"keyword": "Šakotis", "category": "GROCERIES", "type": "EXPENSE"}]
                """;
        mockMvc.perform(post("/api/categories/rules/batch").with(loggedInAs(OTHER_USER_ID))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());

        sendCsv("/api/transaction/previewCsv")
                .andExpect(jsonPath("$[0].trDto.category").value("MISCELLANEOUS"))
                .andExpect(jsonPath("$[0].isUncategorized").value(true));
        assertThat(ruleRepository.findByUserId(USER_ID)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({
            "expnse,  GROCERIES, 4001",
            "INCOME,  GROCERIES, 4002",
            "EXPENSE, GIFT,      4002",
            "EXPENSE, GROCERY,   4002",
    })
    void rejectsTheWholeBatchWhenOneRuleHasAnUnknownTypeOrCategory(String type, String category, int errorCode) throws Exception {
        String body = """
                [{"keyword": "IKI", "category": "GROCERIES", "type": "EXPENSE"},
                 {"keyword": "PAVYZDYS", "category": "%s", "type": "%s"}]
                """.formatted(category, type);

        mockMvc.perform(post("/api/categories/rules/batch").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(errorCode));

        assertThat(ruleRepository.findByUserId(USER_ID)).isEmpty();
    }

    // Two of the rules save the default category, which still counts as categorized
    private void saveRulesForVariedCsv() throws Exception {
        saveRule("Pavyzdys", "GROCERIES", "EXPENSE");
        saveRule("Pavyzdys kavinė", "MISCELLANEOUS", "EXPENSE");
        saveRule("Taupyklė", "OTHER", "INCOME");
    }

    private void saveRule(String category, String type) throws Exception {
        saveRule("Šakotis", category, type);
    }

    private void saveRule(String keyword, String category, String type) throws Exception {
        String body = """
                [{"keyword": "%s", "category": "%s", "type": "%s"}]
                """.formatted(keyword, category, type);
        mockMvc.perform(post("/api/categories/rules/batch").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
    }

    private ResultActions sendCsv(String url) throws Exception {
        return sendCsv(url, CSV);
    }

    private ResultActions sendCsv(String url, String csv) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "seb.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
        return mockMvc.perform(multipart(url).file(file))
                .andExpect(status().isOk());
    }
}
