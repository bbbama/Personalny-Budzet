package org.example.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.example.entity.TransactionCategory;
import org.example.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTransactionRequest(
        @NotNull @Positive(message = "Amount must be positive")
        BigDecimal amount,

        @NotNull(message = "Type is required")
        TransactionType type,

        @NotNull(message = "Category is required")
        TransactionCategory category,

        String description,

        @NotNull(message = "Date is required")
        LocalDate date,

        @NotNull(message = "Account ID is required")
        Long accountId
) {}
