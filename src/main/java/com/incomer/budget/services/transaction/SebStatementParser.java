package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.BankStatementRow;
import com.incomer.budget.enums.TransactionType;
import com.incomer.budget.exceptions.AppException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SebStatementParser implements BankStatementParser {

    @Override
    public List<BankStatementRow> parse(MultipartFile file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return readRows(reader);
        } catch (IllegalArgumentException | DateTimeParseException | UncheckedIOException e) {
            // What Commons CSV and the date and number parsers throw for a file in another format.
            // Their messages quote cells from the file, so they are not passed on.
            throw new AppException(
                    "Could not read the CSV file. Upload a SEB bank statement export without changes.",
                    HttpStatus.BAD_REQUEST,
                    4005
            );
        }
    }

    private List<BankStatementRow> readRows(BufferedReader reader) throws IOException {
        List<BankStatementRow> rows = new ArrayList<>();

        reader.readLine(); // The first line is about the statement, and the second has the column names
        String headerLine = reader.readLine();
        if (headerLine == null) {
            return rows;
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setQuote('"')
                .setIgnoreEmptyLines(true)
                .setHeader(columnNames(headerLine))
                .build();

        try (CSVParser parser = new CSVParser(reader, format)) {
            for (CSVRecord record : parser) {
                rows.add(toRow(record));
            }
        }
        return rows;
    }

    private String[] columnNames(String headerLine) {
        String header = headerLine.trim();
        if (header.endsWith(";")) {
            header = header.substring(0, header.length() - 1);
        }
        return Arrays.stream(header.split(";"))
                .map(name -> name.replace("\"", "").trim())
                .toArray(String[]::new);
    }

    private BankStatementRow toRow(CSVRecord record) {
        LocalDate date = LocalDate.parse(record.get("DATA"));
        BigDecimal amount = new BigDecimal(record.get("SUMA").replace(",", "."));
        TransactionType type = "D".equalsIgnoreCase(record.get("DEBETAS/KREDITAS")) ? TransactionType.EXPENSE : TransactionType.INCOME;
        String payee = record.get("MOKĖTOJO ARBA GAVĖJO PAVADINIMAS");
        String purpose = record.get("MOKĖJIMO PASKIRTIS");

        // The -1 keeps empty parts, so a purpose of only commas still has a first part
        String purposeStart = purpose.split(",", -1)[0].trim();

        // When one of the two is empty, the other is used for both
        String description = purposeStart.isBlank() ? payee : purposeStart;
        String merchant = payee.isBlank() ? description : payee;

        return new BankStatementRow(date, amount, type, merchant, description);
    }
}
