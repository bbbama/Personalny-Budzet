package org.example.service;

import org.example.dto.AccountResponse;
import org.example.dto.CreateAccountRequest;
import org.example.entity.Account;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(accountRepository, transactionRepository);
    }

    @Test
    void shouldReturnAllAccounts() {
        when(accountRepository.findAll()).thenReturn(List.of(new Account("Konto główne")));
        List<AccountResponse> accounts = accountService.getAllAccounts();
        assertEquals(1, accounts.size());
        assertEquals("Konto główne", accounts.getFirst().name());
    }

    @Test
    void shouldReturnAccountById() {
        Account account = new Account("Oszczędności");
        account.setId(1L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponse response = accountService.getAccountById(1L);
        assertEquals("Oszczędności", response.name());
    }

    @Test
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> accountService.getAccountById(99L));
    }

    @Test
    void shouldCreateAccount() {
        CreateAccountRequest request = new CreateAccountRequest("Nowe konto");
        when(accountRepository.existsByNameIgnoreCase("Nowe konto")).thenReturn(false);
        when(accountRepository.save(any())).thenAnswer(inv -> {
            Account a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        AccountResponse response = accountService.createAccount(request);
        assertEquals("Nowe konto", response.name());
        assertEquals(BigDecimal.ZERO, response.balance());
    }

    @Test
    void shouldThrowWhenDuplicateName() {
        CreateAccountRequest request = new CreateAccountRequest("Konto");
        when(accountRepository.existsByNameIgnoreCase("Konto")).thenReturn(true);
        assertThrows(ConflictException.class, () -> accountService.createAccount(request));
    }

    @Test
    void shouldDeleteAccountWithoutTransactions() {
        Account account = new Account("Konto");
        account.setId(1L);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transactionRepository.existsByAccountId(1L)).thenReturn(false);

        accountService.deleteAccount(1L);
        verify(accountRepository).delete(account);
    }

    @Test
    void shouldThrowWhenDeletingAccountWithTransactions() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(new Account("Konto")));
        when(transactionRepository.existsByAccountId(1L)).thenReturn(true);

        assertThrows(ConflictException.class, () -> accountService.deleteAccount(1L));
    }
}
