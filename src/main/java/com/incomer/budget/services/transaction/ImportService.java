package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.TransactionResponseDto;
import com.incomer.budget.models.transaction.Transaction;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ImportService {
    List<TransactionResponseDto> parseCsv(MultipartFile file, Long id, boolean autoUpdateRules) throws IOException;
    }
