package org.example.service;

import org.example.dto.CreateTransactionRequest;
import org.example.dto.SummaryResponse;
import org.example.entity.Account;
import org.example.entity.Transaction;
import org.example.entity.TransactionCategory;
import org.example.entity.TransactionType;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private AccountRepository accountRepository;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(transactionRepository, accountRepository);
    }

    @Test
    void shouldCreateIncomeTransactionAndIncreaseBalance() {
        Account account = new Account("Konto");
        account.setId(1L);
        account.setBalance(BigDecimal.valueOf(100));

        CreateTransactionRequest request = new CreateTransactionRequest(
                BigDecimal.valueOf(50), TransactionType.INCOME, TransactionCategory.WYNAGRODZENIE,
                null, LocalDate.now(), 1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        var response = transactionService.createTransaction(request);
        assertEquals(BigDecimal.valueOf(50), response.amount());
        assertEquals(TransactionType.INCOME, response.type());
        assertEquals(BigDecimal.valueOf(150), account.getBalance());
    }

    @Test
    void shouldCreateExpenseTransactionAndDecreaseBalance() {
        Account account = new Account("Konto");
        account.setId(1L);
        account.setBalance(BigDecimal.valueOf(100));

        CreateTransactionRequest request = new CreateTransactionRequest(
                BigDecimal.valueOf(30), TransactionType.EXPENSE, TransactionCategory.JEDZENIE,
                "Lunch", LocalDate.now(), 1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        var response = transactionService.createTransaction(request);
        assertEquals(BigDecimal.valueOf(30), response.amount());
        assertEquals(TransactionCategory.JEDZENIE, response.category());
        assertEquals(BigDecimal.valueOf(70), account.getBalance());
    }

    @Test
    void shouldThrowWhenAccountNotFound() {
        CreateTransactionRequest request = new CreateTransactionRequest(
                BigDecimal.TEN, TransactionType.INCOME, TransactionCategory.INNE,
                null, LocalDate.now(), 99L);

        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> transactionService.createTransaction(request));
    }

    @Test
    void shouldThrowWhenInsufficientFunds() {
        Account account = new Account("Konto");
        account.setId(1L);
        account.setBalance(BigDecimal.valueOf(20));

        CreateTransactionRequest request = new CreateTransactionRequest(
                BigDecimal.valueOf(30), TransactionType.EXPENSE, TransactionCategory.JEDZENIE,
                null, LocalDate.now(), 1L);

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        assertThrows(org.example.exception.BadRequestException.class, 
                () -> transactionService.createTransaction(request));
        assertEquals(BigDecimal.valueOf(20), account.getBalance());
    }

    @Test
    void shouldDeleteTransactionAndReverseBalance() {
        Account account = new Account("Konto");
        account.setId(1L);
        account.setBalance(BigDecimal.valueOf(100));

        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setAmount(BigDecimal.valueOf(30));
        transaction.setType(TransactionType.EXPENSE);
        transaction.setCategory(TransactionCategory.JEDZENIE);
        transaction.setAccount(account);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        transactionService.deleteTransaction(1L);
        assertEquals(BigDecimal.valueOf(130), account.getBalance());
        verify(transactionRepository).delete(transaction);
    }

    @Test
    void shouldReturnSummary() {
        when(transactionRepository.sumByType(TransactionType.INCOME)).thenReturn(BigDecimal.valueOf(1000));
        when(transactionRepository.sumByType(TransactionType.EXPENSE)).thenReturn(BigDecimal.valueOf(400));
        when(transactionRepository.sumExpensesGroupedByCategory()).thenReturn(List.of(
                new Object[]{TransactionCategory.JEDZENIE, BigDecimal.valueOf(200)},
                new Object[]{TransactionCategory.TRANSPORT, BigDecimal.valueOf(200)}
        ));

        SummaryResponse summary = transactionService.getSummary();
        assertEquals(BigDecimal.valueOf(1000), summary.totalIncome());
        assertEquals(BigDecimal.valueOf(400), summary.totalExpense());
        assertEquals(2, summary.expensesByCategory().size());
        assertEquals(BigDecimal.valueOf(200), summary.expensesByCategory().get("JEDZENIE"));
    }
}
