package org.example.service;

import org.example.dto.AccountResponse;
import org.example.dto.CreateAccountRequest;
import org.example.entity.Account;
import org.example.exception.ConflictException;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.AccountRepository;
import org.example.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        return AccountResponse.from(account);
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        if (accountRepository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("Account with name '" + request.name() + "' already exists");
        }
        Account account = new Account(request.name());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        if (transactionRepository.existsByAccountId(id)) {
            throw new ConflictException("Cannot delete account with existing transactions");
        }
        accountRepository.delete(account);
    }
}
