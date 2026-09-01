package com.incomer.budget.services.transaction;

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

    private final CategoryRuleRepository ruleRepository;
    private final TransactionService transactionService;
    private final CategorizationService categorizationService;

    public ImportServiceImpl(CategoryRuleRepository ruleRepository, TransactionService transactionService, CategorizationService categorizationService) {
        this.ruleRepository = ruleRepository;
        this.transactionService = transactionService;
        this.categorizationService = categorizationService;
    }
    @Override
    public List<Transaction> parseCsv(MultipartFile file, Long id) throws IOException {
        List<Transaction> transactions = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(';')
                .setQuote('"')
                .setIgnoreEmptyLines(true)
                .build();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            // Skip metadata row manually
            reader.readLine();

            try (CSVParser parser = new CSVParser(reader, format.builder().setHeader().setSkipHeaderRecord(true).build())) {
                for (CSVRecord record : parser) {
                    // Just for SEB for now
                    String dateStr = record.get("DATA");
                    String rawAmount = record.get("SUMA");
                    String merchant = record.get("MOKĖTOJO ARBA GAVĖJO PAVADINIMAS");
                    String rawDescription = record.get("MOKĖJIMO PASKIRTIS");
                    String flowType = record.get("DEBETAS/KREDITAS");

                    double dblAmount = Double.parseDouble(rawAmount.replace(",", "."));
                    BigDecimal amount = BigDecimal.valueOf(dblAmount * 100);
                    String type = "D".equalsIgnoreCase(flowType) ? "expense" : "income";
                    LocalDate date = LocalDate.parse(dateStr);
                    String[] description = rawDescription.split(",");

                    if (type.equals("expense")) {
                        String rawCategory = categorizationService.determineCategory(id, merchant, "MISCELLANEOUS");
                        ExpenseCategories category = ExpenseCategories.valueOf(rawCategory);
                        ExpenseModel model = new ExpenseModel(id, amount, date, category, description[0]);
                        transactions.add(model);
                    } else {
                        String rawCategory = categorizationService.determineCategory(id, merchant, "OTHER");
                        IncomeCategories category = IncomeCategories.valueOf(rawCategory);
                        IncomeModel model = new IncomeModel(id, amount, date, category, description[0]);
                        transactions.add(model);
                    }
                }
            }
        }
        return transactions;
    }
}
