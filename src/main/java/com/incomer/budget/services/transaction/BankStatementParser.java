package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.BankStatementRow;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface BankStatementParser {
    // Throws an AppException with code 4005 if the file is not in the bank's format
    List<BankStatementRow> parse(MultipartFile file) throws IOException;
}
