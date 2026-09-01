package com.incomer.budget.services.transaction;

import com.incomer.budget.models.transaction.Transaction;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ImportService {
    List<Transaction> parseCsv(MultipartFile file, Long id) throws IOException;
    }
