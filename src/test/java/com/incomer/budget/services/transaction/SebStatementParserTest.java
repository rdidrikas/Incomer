package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.BankStatementRow;
import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.exceptions.AppException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SebStatementParserTest {

    private final SebStatementParser parser = new SebStatementParser();

    @Test
    void readsTheNeededColumnsOfEveryRow() throws IOException {
        List<BankStatementRow> rows = parse("""
                "Sąskaitos išrašas";"2025-01-01 - 2025-01-31";
                "DOK NR."; "DATA";"VALIUTA";"SUMA";"MOKĖTOJO ARBA GAVĖJO PAVADINIMAS";"MOKĖJIMO PASKIRTIS";"DEBETAS/KREDITAS";
                1;2025-01-15;EUR;12,50;Šakotis;Testinis pirkinys;D;

                2;2025-01-16;EUR;1200,00;Išgalvota įmonė;Atlyginimas;K;
                """);

        assertThat(rows).containsExactly(
                new BankStatementRow(LocalDate.of(2025, 1, 15), new BigDecimal("12.50"), TransactionType.EXPENSE, "Šakotis", "Testinis pirkinys"),
                new BankStatementRow(LocalDate.of(2025, 1, 16), new BigDecimal("1200.00"), TransactionType.INCOME, "Išgalvota įmonė", "Atlyginimas"));
    }

    @ParameterizedTest
    @CsvSource({"D, EXPENSE", "d, EXPENSE", "K, INCOME", "k, INCOME"})
    void readsTheTypeInAnyLetterCase(String flow, TransactionType expectedType) throws IOException {
        assertThat(parseRow("2025-01-15;12,50;Šakotis;Testinis pirkinys;" + flow + ";").type()).isEqualTo(expectedType);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', ignoreLeadingAndTrailingWhitespace = false, value = {
            // payee|purpose|merchant|description
            "Šakotis|Pirkinys kortele , kvitas 123, Vilnius|Šakotis|Pirkinys kortele",
            "Šakotis|''|Šakotis|Šakotis",
            "Šakotis|  |Šakotis|Šakotis",
            "''|Banko mokestis, sausis|Banko mokestis|Banko mokestis",
            "  |Banko mokestis|Banko mokestis|Banko mokestis",
            "''|''|''|''",
            // Nothing before the first comma counts as an empty purpose
            "Šakotis|,|Šakotis|Šakotis",
            "Šakotis|,,,|Šakotis|Šakotis",
            "Šakotis| , |Šakotis|Šakotis",
            "Šakotis|, kvitas 123|Šakotis|Šakotis",
            "''|,|''|''",
            // Only the purpose is trimmed
            " Šakotis |''| Šakotis | Šakotis ",
    })
    void usesThePayeeAndThePurposeInPlaceOfEachOther(String payee, String purpose, String merchant, String description) throws IOException {
        BankStatementRow row = parseRow("2025-01-15;12,50;" + payee + ";" + purpose + ";D;");

        assertThat(row.merchant()).isEqualTo(merchant);
        assertThat(row.description()).isEqualTo(description);
    }

    @Test
    void readsSemicolonsAndQuotesInsideAQuotedCell() throws IOException {
        BankStatementRow row = parseRow("""
                2025-01-15;12,50;"Taupyklė ""Centras""; filialas";"Grąžinimas; dalis, likutis";K;""");

        assertThat(row.merchant()).isEqualTo("Taupyklė \"Centras\"; filialas");
        assertThat(row.description()).isEqualTo("Grąžinimas; dalis");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "15.01.2025;12,50;Šakotis;Testinis pirkinys;D;",
            "2025-01-15;daug;Šakotis;Testinis pirkinys;D;",
            "2025-01-15;12,50;Šakotis",
    })
    void rejectsARowThatCannotBeRead(String row) {
        assertUnreadable(withHeader(row));
    }

    @Test
    void rejectsAFileWithOtherColumns() {
        assertUnreadable("""
                Account statement
                Date;Amount;Payee
                2025-01-15;10.00;Shop
                """);
    }

    private void assertUnreadable(String csv) {
        assertThatThrownBy(() -> parse(csv)).isInstanceOfSatisfying(AppException.class, e -> {
            assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(e.getErrorCode()).isEqualTo(4005);
        });
    }

    private BankStatementRow parseRow(String row) throws IOException {
        List<BankStatementRow> rows = parse(withHeader(row));
        assertThat(rows).hasSize(1);
        return rows.get(0);
    }

    private String withHeader(String row) {
        return """
                Sąskaitos išrašas
                DATA;SUMA;MOKĖTOJO ARBA GAVĖJO PAVADINIMAS;MOKĖJIMO PASKIRTIS;DEBETAS/KREDITAS;
                """ + row;
    }

    private List<BankStatementRow> parse(String csv) throws IOException {
        return parser.parse(new MockMultipartFile("file", "seb.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)));
    }
}
