package org.example.service;

import org.example.dto.CreateTransactionRequest;
import org.example.dto.SummaryResponse;
import org.example.dto.TransactionResponse;
import org.example.entity.Account;
import org.example.entity.Transaction;
import org.example.entity.TransactionType;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    public List<TransactionResponse> getTransactions(LocalDate from, LocalDate to, TransactionType type) {
        return transactionRepository.findByFilters(from, to, type).stream()
                .map(TransactionResponse::from)
                .toList();
    }

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        Account account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + request.accountId()));

        Transaction transaction = new Transaction();
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setCategory(request.category());
        transaction.setDescription(request.description());
        transaction.setDate(request.date());
        transaction.setAccount(account);

        BigDecimal delta;
        if (request.type() == TransactionType.INCOME) {
            delta = request.amount();
        } else {
            delta = request.amount().negate();
        }

        BigDecimal newBalance = account.getBalance().add(delta);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new org.example.exception.BadRequestException("Insufficient funds on account");
        }

        account.setBalance(newBalance);
        accountRepository.save(account);

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));

        Account account = transaction.getAccount();
        BigDecimal reverseDelta;
        if (transaction.getType() == TransactionType.INCOME) {
            reverseDelta = transaction.getAmount().negate();
        } else {
            reverseDelta = transaction.getAmount();
        }
        account.setBalance(account.getBalance().add(reverseDelta));
        accountRepository.save(account);

        transactionRepository.delete(transaction);
    }

    public SummaryResponse getSummary() {
        BigDecimal totalIncome = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpense = transactionRepository.sumByType(TransactionType.EXPENSE);
        List<Object[]> rows = transactionRepository.sumExpensesGroupedByCategory();

        Map<String, BigDecimal> expensesByCategory = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String categoryName;
            if (row[0] != null) {
                categoryName = row[0].toString();
            } else {
                categoryName = "UNKNOWN";
            }
            expensesByCategory.put(categoryName, (BigDecimal) row[1]);
        }

        return new SummaryResponse(totalIncome, totalExpense, expensesByCategory);
    }
}
