package com.incomer.budget.services.transaction;

import com.incomer.budget.dto.transaction.CsvTransactionDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ImportService {
    List<CsvTransactionDto> parseCsv(MultipartFile file, Long id) throws IOException;
    }
