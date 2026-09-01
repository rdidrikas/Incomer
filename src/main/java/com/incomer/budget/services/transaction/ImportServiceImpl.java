package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.enums.ExpenseCategories;
import com.incomer.budget.enums.IncomeCategories;
import com.incomer.budget.models.CategoryRule;
import com.incomer.budget.models.transaction.ExpenseModel;
import com.incomer.budget.models.transaction.IncomeModel;
import com.incomer.budget.models.transaction.Transaction;
import com.incomer.budget.repositories.transactions.CategoryRuleRepository;
import com.incomer.budget.services.category.CategorizationService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

@Service
public class ImportServiceImpl implements ImportService {

    private final CategorizationService categorizationService;

    public ImportServiceImpl(CategorizationService categorizationService) {
        this.categorizationService = categorizationService;
    }
    @Override
    public List<TransactionResponseDto> parseCsv(MultipartFile file, Long id, boolean autoUpdateRules) throws IOException {
        List<TransactionResponseDto> transactions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            // Skip metadata row manually
            // 1. Skip metadata row (Line 1)
            reader.readLine();

            // 2. Read raw header row (Line 2)
            String headerLine = reader.readLine();
            if (headerLine == null) {
                return transactions;
            }

            // 3. Strip trailing semicolon and quotes from the header line
            headerLine = headerLine.trim();
            if (headerLine.endsWith(";")) {
                headerLine = headerLine.substring(0, headerLine.length() - 1);
            }

            // 4. Clean column names into an array
            String[] headers = java.util.Arrays.stream(headerLine.split(";"))
                    .map(h -> h.replace("\"", "").trim())
                    .toArray(String[]::new);

            // 5. Configure format with the explicit cleaned headers
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setDelimiter(';')
                    .setQuote('"')
                    .setIgnoreEmptyLines(true)
                    .setHeader(headers)
                    .build();

            try (CSVParser parser = new CSVParser(reader, format)) {
                for (CSVRecord record : parser) {
                    // Just for SEB for now
                    String dateStr = record.get("DATA");
                    String rawAmount = record.get("SUMA");
                    String merchant = record.get("MOKĖTOJO ARBA GAVĖJO PAVADINIMAS");
                    String rawDescription = record.get("MOKĖJIMO PASKIRTIS");
                    String flowType = record.get("DEBETAS/KREDITAS");

                    BigDecimal amount = new BigDecimal(rawAmount.replace(",", "."));
                    String type = "D".equalsIgnoreCase(flowType) ? "expense" : "income";
                    LocalDate date = LocalDate.parse(dateStr);
                    String displayDescription = (rawDescription != null && !rawDescription.isBlank())
                            ? rawDescription.split(",")[0].trim()
                            : (merchant != null ? merchant : "Imported Transaction");

                    String rawCategory;
                    if (type.equals("expense")) {
                        rawCategory = categorizationService.determineCategory(id, merchant, "MISCELLANEOUS");
                        // Basically have here a check if there was a rule for that keyword and if not give a pop up to the user
                        // where he can select the part of the company name/description will be the keyword and to
                        // which category it correlates
                    } else {
                        rawCategory = categorizationService.determineCategory(id, merchant, "OTHER");
                    }
                    TransactionResponseDto t = new TransactionResponseDto(0L, id, type, amount, rawCategory, displayDescription, date); // 0 is just a placeholder, doesnt mean anything
                    transactions.add(t);
                }
            }
        }
        return transactions;
    }
}
