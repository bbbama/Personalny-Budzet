package org.example.dto;

import org.example.entity.Transaction;
import org.example.entity.TransactionCategory;
import org.example.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        BigDecimal amount,
        TransactionType type,
        TransactionCategory category,
        String description,
        LocalDate date,
        Long accountId,
        String accountName,
        LocalDateTime createdAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getAmount(),
                t.getType(),
                t.getCategory(),
                t.getDescription(),
                t.getDate(),
                t.getAccount().getId(),
                t.getAccount().getName(),
                t.getCreatedAt()
        );
    }
}
