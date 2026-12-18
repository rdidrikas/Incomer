package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.services.category.CategorizationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ImportServiceImplTest {

    private static final Long USER_ID = 1L;

    @Mock
    private CategorizationService categorizationService;

    @InjectMocks
    private ImportServiceImpl importService;

    @ParameterizedTest
    @CsvSource({"EXPENSE, D, GROCERIES", "expense, D, GROCERIES", "INCOME, K, GIFT", "income, K, GIFT"})
    void appliesRuleRegardlessOfTypeAndTextCase(String ruleType, String flow, String category) throws IOException {
        CsvTransactionDto result = importOne("Šakotis Vilnius", flow, rule(1L, "šakotis", category, ruleType));

        assertThat(result.trDto().category()).isEqualTo(category);
        assertThat(result.isUncategorized()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"D, GROCERIES", "K, GIFT"})
    void usesTheRuleForTheTransactionType(String flow, String expectedCategory) throws IOException {
        CsvTransactionDto result = importOne("Pavyzdys", flow,
                rule(1L, "PAVYZDYS", "GROCERIES", "EXPENSE"),
                rule(2L, "PAVYZDYS", "GIFT", "INCOME"));

        assertThat(result.trDto().category()).isEqualTo(expectedCategory);
        assertThat(result.isUncategorized()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"D, MISCELLANEOUS, EXPENSE", "K, OTHER, INCOME"})
    void doesNotAskAgainWhenTheDefaultCategoryWasSavedAsARule(String flow, String category, String type) throws IOException {
        CsvTransactionDto result = importOne("Pavyzdys", flow, rule(1L, "PAVYZDYS", category, type));

        assertThat(result.trDto().category()).isEqualTo(category);
        assertThat(result.isUncategorized()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"D, MISCELLANEOUS, INCOME", "K, OTHER, EXPENSE"})
    void usesTheDefaultAndAsksWhenNoRuleMatches(String flow, String defaultCategory, String otherType) throws IOException {
        CsvTransactionDto result = importOne("Viking", flow,
                rule(1L, "IKI", "GROCERIES", "EXPENSE"),
                rule(2L, "VIKING", "GIFT", otherType));

        assertThat(result.trDto().category()).isEqualTo(defaultCategory);
        assertThat(result.isUncategorized()).isTrue();
    }

    @Test
    void prefersTheLongestMatchingKeyword() throws IOException {
        CategoryRule general = rule(1L, "PAVYZDYS", "GROCERIES", "EXPENSE");
        CategoryRule specific = rule(2L, "PAVYZDYS KAVINĖ", "GOING_OUT", "EXPENSE");

        assertThat(importOne("Pavyzdys kavinė", "D", general, specific).trDto().category()).isEqualTo("GOING_OUT");
        assertThat(importOne("Pavyzdys kavinė", "D", specific, general).trDto().category()).isEqualTo("GOING_OUT");
    }

    @Test
    void prefersTheNewestRuleWhenKeywordsAreEquallyLong() throws IOException {
        CategoryRule older = rule(1L, "PAVYZDYS", "MISCELLANEOUS", "EXPENSE");
        CategoryRule newer = rule(2L, "PAVYZDYS", "GROCERIES", "EXPENSE");

        assertThat(importOne("Pavyzdys", "D", older, newer).trDto().category()).isEqualTo("GROCERIES");
        assertThat(importOne("Pavyzdys", "D", newer, older).trDto().category()).isEqualTo("GROCERIES");
    }

    private CsvTransactionDto importOne(String merchant, String flow, CategoryRule... rules) throws IOException {
        when(categorizationService.getAllRules(USER_ID)).thenReturn(List.of(rules));
        String csv = """
                Sąskaitos išrašas
                DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
                2025-01-15;12,50;%s;Testinis mokėjimas;%s;
                """.formatted(merchant, flow);
        MockMultipartFile file = new MockMultipartFile("file", "seb.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        List<CsvTransactionDto> result = importService.parseCsv(file, USER_ID);

        assertThat(result).hasSize(1);
        return result.get(0);
    }

    private CategoryRule rule(Long id, String keyword, String category, String type) {
        CategoryRule rule = new CategoryRule(USER_ID, keyword, category, TransactionType.parse(type));
        ReflectionTestUtils.setField(rule, "id", id);
        return rule;
    }
}
