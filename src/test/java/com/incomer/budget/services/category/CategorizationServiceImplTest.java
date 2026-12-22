package com.incomer.budget.services.category;

import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.CategoryRuleDto;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategorizationServiceImplTest {

    private static final Long USER_ID = 1L;

    @Mock
    private CategoryRuleRepository ruleRepository;

    @InjectMocks
    private CategorizationServiceImpl categorizationService;

    @Test
    void createsARuleForANewKeyword() {
        storedRules("ŠAKOTIS");

        saveRule(" šakotis ", "GROCERIES", "EXPENSE");

        assertCreated("ŠAKOTIS", "GROCERIES", "EXPENSE");
    }

    @Test
    void updatesTheCategoryOfAnExistingRule() {
        CategoryRule existing = new CategoryRule(USER_ID, "PAVYZDYS", "MISCELLANEOUS", TransactionType.EXPENSE);
        storedRules("PAVYZDYS", existing);

        saveRule("Pavyzdys", "GROCERIES", "expense");

        assertThat(existing.getCategory()).isEqualTo("GROCERIES");
        verify(ruleRepository).saveAll(List.of(existing));
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void updatesEveryDuplicateOfAnExistingRule() {
        CategoryRule first = new CategoryRule(USER_ID, "PAVYZDYS", "MISCELLANEOUS", TransactionType.EXPENSE);
        CategoryRule second = new CategoryRule(USER_ID, "PAVYZDYS", "TRAVEL", TransactionType.EXPENSE);
        storedRules("PAVYZDYS", first, second);

        saveRule("PAVYZDYS", "GROCERIES", "EXPENSE");

        assertThat(List.of(first, second)).extracting(CategoryRule::getCategory).containsOnly("GROCERIES");
        verify(ruleRepository).saveAll(List.of(first, second));
        verify(ruleRepository, never()).save(any());
    }

    @Test
    void keepsSeparateRulesForIncomeAndExpenses() {
        CategoryRule expense = new CategoryRule(USER_ID, "PAVYZDYS", "GROCERIES", TransactionType.EXPENSE);
        storedRules("PAVYZDYS", expense);

        saveRule("PAVYZDYS", "GIFT", "INCOME");

        assertThat(expense.getCategory()).isEqualTo("GROCERIES");
        assertCreated("PAVYZDYS", "GIFT", "INCOME");
    }

    @Test
    void doesNotUpdateAKeywordThatDiffersOnlyInAccents() {
        // MySQL's default collation returns this rule when searching for ŠIAULIAI
        CategoryRule withoutAccent = new CategoryRule(USER_ID, "SIAULIAI", "TRAVEL", TransactionType.EXPENSE);
        storedRules("ŠIAULIAI", withoutAccent);

        saveRule("ŠIAULIAI", "GROCERIES", "EXPENSE");

        assertThat(withoutAccent.getCategory()).isEqualTo("TRAVEL");
        assertCreated("ŠIAULIAI", "GROCERIES", "EXPENSE");
    }

    @Test
    void savesTheSameKeywordWhateverTheServerLanguage() {
        Locale serverLocale = Locale.getDefault();
        // Turkish uppercases i to İ
        Locale.setDefault(Locale.forLanguageTag("tr"));
        try {
            storedRules("IKI");

            saveRule("iki", "GROCERIES", "EXPENSE");

            assertCreated("IKI", "GROCERIES", "EXPENSE");
        } finally {
            Locale.setDefault(serverLocale);
        }
    }

    @ParameterizedTest
    @EnumSource(TransactionType.class)
    void matchesARuleRegardlessOfTextCase(TransactionType type) {
        CategoryRule rule = rule(1L, "šakotis", type);

        assertThat(match("Šakotis Vilnius", type, rule)).contains(rule);
    }

    @Test
    void matchesOnlyRulesForTheTransactionType() {
        CategoryRule expense = rule(1L, "PAVYZDYS", TransactionType.EXPENSE);
        CategoryRule income = rule(2L, "PAVYZDYS", TransactionType.INCOME);

        assertThat(match("Pavyzdys", TransactionType.EXPENSE, expense, income)).contains(expense);
        assertThat(match("Pavyzdys", TransactionType.INCOME, expense, income)).contains(income);
    }

    @ParameterizedTest
    @CsvSource({"EXPENSE, INCOME", "INCOME, EXPENSE"})
    void matchesNothingForPartOfAWordOrTheOtherType(TransactionType type, TransactionType otherType) {
        assertThat(match("Viking", type, rule(1L, "IKI", type), rule(2L, "VIKING", otherType))).isEmpty();
    }

    @Test
    void prefersTheLongestMatchingKeyword() {
        CategoryRule specific = rule(1L, "PAVYZDYS KAVINĖ", TransactionType.EXPENSE);
        CategoryRule general = rule(2L, "PAVYZDYS", TransactionType.EXPENSE);

        assertThat(match("Pavyzdys kavinė", TransactionType.EXPENSE, general, specific)).contains(specific);
        assertThat(match("Pavyzdys kavinė", TransactionType.EXPENSE, specific, general)).contains(specific);
    }

    @Test
    void prefersTheNewestRuleWhenKeywordsAreEquallyLong() {
        CategoryRule older = rule(1L, "PAVYZDYS", TransactionType.EXPENSE);
        CategoryRule newer = rule(2L, "PAVYZDYS", TransactionType.EXPENSE);

        assertThat(match("Pavyzdys", TransactionType.EXPENSE, older, newer)).contains(newer);
        assertThat(match("Pavyzdys", TransactionType.EXPENSE, newer, older)).contains(newer);
    }

    private Optional<CategoryRule> match(String merchant, TransactionType type, CategoryRule... rules) {
        return categorizationService.findMatchingRule(List.of(rules), merchant, type);
    }

    private CategoryRule rule(Long id, String keyword, TransactionType type) {
        CategoryRule rule = new CategoryRule(USER_ID, keyword, "ANY", type);
        ReflectionTestUtils.setField(rule, "id", id);
        return rule;
    }

    private void storedRules(String searchedKeyword, CategoryRule... rules) {
        when(ruleRepository.findByUserIdAndKeywordIgnoreCase(USER_ID, searchedKeyword)).thenReturn(List.of(rules));
    }

    private void saveRule(String keyword, String category, String type) {
        categorizationService.saveRuleBatch(USER_ID, List.of(new CategoryRuleDto(keyword, category, type)));
    }

    private void assertCreated(String keyword, String category, String type) {
        ArgumentCaptor<CategoryRule> created = ArgumentCaptor.forClass(CategoryRule.class);
        verify(ruleRepository).save(created.capture());
        assertThat(created.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(created.getValue().getKeyword()).isEqualTo(keyword);
        assertThat(created.getValue().getCategory()).isEqualTo(category);
        assertThat(created.getValue().getType()).isEqualTo(TransactionType.parse(type));
        verify(ruleRepository, never()).saveAll(any());
    }
}
