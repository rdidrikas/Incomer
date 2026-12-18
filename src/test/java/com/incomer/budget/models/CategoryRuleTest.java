package com.incomer.budget.models;

import com.incomer.budget.enums.TransactionType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryRuleTest {

    @ParameterizedTest
    @CsvSource({
            // Letter case
            "MAXIMA,        maxima vilnius",
            "maxima,        MAXIMA VILNIUS",
            "ąžuolas,       Kavinė ĄŽUOLAS",
            "ĄŽUOLAS,       kavinė ąžuolas",
            // Lithuanian letter at the start or end
            "ŠAKOTIS,       Kepykla Šakotis Vilnius",
            "GRAŽUOLĖ,      Salonas Gražuolė Kaunas",
            "KEBABŽ,        Kebabž",
            // Punctuation at the start or end
            "UAB.,          Pavyzdys UAB. Vilnius",
            "UAB.,          Pavyzdys UAB.",
            "(LT),          Pavyzdys (LT) Kaunas",
            "*SHOP*,        pay *shop* 123",
            // Whole word next to punctuation
            "IKI,           IKI-123",
            "IKI,           'UAB \"IKI\", Vilnius'",
    })
    void matchesKeywordAsWholeWord(String keyword, String text) {
        assertThat(matches(keyword, text)).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "IKI,     VIKING",
            "IKI,     IKIS",
            "IKI,     IKI24",
            "IKI,     IKIŠ",
            "IKI,     ŽIKI",
            "ŠAKOTIS, ŽŠAKOTIS",
            "UAB.,    XUAB. Vilnius",
            "A.B,     AXB",
    })
    void doesNotMatchPartOfAWordOrOtherText(String keyword, String text) {
        assertThat(matches(keyword, text)).isFalse();
    }

    private boolean matches(String keyword, String text) {
        CategoryRule rule = new CategoryRule(1L, keyword, "GROCERIES", TransactionType.EXPENSE);
        return rule.getCompiledPattern().matcher(text).find();
    }
}
