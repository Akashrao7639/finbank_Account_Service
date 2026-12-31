package com.finbank.ServiceImp;

import com.finbank.client.CustomerClient;
import com.finbank.dto.*;
import com.finbank.entity.Account;
import com.finbank.entity.LedgerEntry;
import com.finbank.enums.AccountStatus;
import com.finbank.enums.EntryType;
import com.finbank.exception.AccountInactiveException;
import com.finbank.exception.AccountNotFoundException;
import com.finbank.exception.InsufficientBalanceException;
import com.finbank.repo.AccountRepository;
import com.finbank.repo.LedgerRepository;
import com.finbank.service.AccountService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {


    private final AccountRepository accountRepository;

    private final CustomerClient customerClient;

    private final LedgerRepository ledgerRepository;


    /// Account Implementations

    @Override
    @Transactional
    public AccountResponse createAccount(AccountRequest req) {

     CustomerResponse customer= customerClient.getCustomerById(req.getCustomerId());

        Account account=new Account();
              account.setAccountNumber(
                      UUID.randomUUID().toString()
              );

             account.setAccountType(req.getAccountType());
             account.setBalance(BigDecimal.ZERO);
             account.setStatus(AccountStatus.ACTIVE);
             account.setCreatedAt(LocalDateTime.now());
             account.setCustomerId(customer.getCustomerId());

             Account savedAccount=    accountRepository.save(account);

             return  convertToResponse(savedAccount);
    }

    @Override
    public AccountResponse getAccountById(Long accountId) {


     Account account=   accountRepository.findById(accountId)
                .orElseThrow(()-> new RuntimeException("Account not found "));

        return     convertToResponse(account);
    }

    @Override
    public List<AccountResponse> getAccountByCustomerId(Long customerId) {

        return    accountRepository.findByCustomerId(customerId)
                   .stream()
                   .map(this::convertToResponse)
                   .toList();

    }




    private AccountResponse convertToResponse(Account account){

        AccountResponse response=new AccountResponse();

         response.setAccountId(account.getAccountId());
         response.setAccountNumber(account.getAccountNumber());
         response.setAccountType(account.getAccountType());
         response.setBalance(account.getBalance());
         response.setStatus(account.getStatus());
         response.setCreatedAt(account.getCreatedAt());
         response.setCustomerId(account.getCustomerId());

         return response;
    }


    /// Transaction Implementations


    @Override
    @Transactional
    public BalanceResponse deposit(Long accountId, MoneyRequest request) {

        Account account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
        /// Getting OpeningBalance before Deposited
          BigDecimal openingBalance=account.getBalance();

        validateActiveAccount(account);

        BigDecimal updatedBalance = account
                .getBalance()
                .add(request.getAmount());

        account.setBalance(updatedBalance);

        /// Getting ClosingBalance ofter Deposited
        BigDecimal closingBalance=account.getBalance();

        accountRepository.save(account);

        /// Save CREDIT ledger entry

        saveLedgerEntry(
                accountId,
                EntryType.CREDIT,
                request.getAmount(),
                openingBalance,
                closingBalance,
                "Cash Deposit"
        );

        return new BalanceResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getBalance(),
                "Deposit successful");
    }

    @Override
    @Transactional
    public BalanceResponse withdraw(Long accountId, MoneyRequest request) {

        Account account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));

        /// Getting OpeningBalance before Withdraw Money
        BigDecimal openingBalance=account.getBalance();

        validateActiveAccount(account);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {

            throw new InsufficientBalanceException("Insufficient account balance");
        }

        BigDecimal updatedBalance = account.getBalance()
                .subtract(request.getAmount());

        account.setBalance(updatedBalance);

        /// Getting ClosingBalance ofter Withdraw Money
        BigDecimal closingBalance=account.getBalance();

        accountRepository.save(account);

        // Save DEBIT ledger entry
        saveLedgerEntry(
                accountId,
                EntryType.DEBIT,
                request.getAmount(),
                openingBalance,
                closingBalance,
                "Cash Withdrawal"
        );

        return new BalanceResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getBalance(),
                "Withdrawal successful");
    }

    @Override
    @Transactional
    public BalanceResponse getBalance(Long accountId) {

        Account account = accountRepository
                .findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));

        return new BalanceResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getBalance(),
                "Balance fetched successfully");
    }

    /// Account Validation

    private void validateActiveAccount(Account account) {

        if (account.getStatus() != AccountStatus.ACTIVE) {

            throw new AccountInactiveException("Account is not active");
        }
    }


    /// Ledger Entry Creation Method

    private void saveLedgerEntry(
            Long accountId,
            EntryType entryType,
            BigDecimal amount,
            BigDecimal openingBalance,
            BigDecimal closingBalance,
            String description) {

        LedgerEntry entry = new LedgerEntry();

        entry.setReferenceId(
                UUID.randomUUID().toString());

        entry.setAccountId(accountId);

        entry.setEntryType(entryType);

        entry.setAmount(amount);

        entry.setOpeningBalance(openingBalance);

        entry.setClosingBalance(closingBalance);

        entry.setDescription(description);

        entry.setCreatedAt(LocalDateTime.now());

        ledgerRepository.save(entry);

    }

/// Implements Ledger History

    @Override
    @Transactional
    public List<LedgerResponse> getLedgerHistory(Long accountId) {

        if (!accountRepository.existsById(accountId)) {

            throw new AccountNotFoundException(
                    "Account not found: " + accountId);
        }

        List<LedgerEntry> entries = ledgerRepository
                .findByAccountIdOrderByLedgerIdDesc(accountId);

        List<LedgerResponse> responses = new ArrayList<>();

        for (LedgerEntry entry : entries) {

            LedgerResponse response = new LedgerResponse();

            response.setLedgerId(entry.getLedgerId());

            response.setReferenceId(entry.getReferenceId());

            response.setAccountId(entry.getAccountId());

            response.setEntryType(entry.getEntryType());

            response.setAmount(entry.getAmount());

            response.setOpeningBalance(
                    entry.getOpeningBalance());

            response.setClosingBalance(
                    entry.getClosingBalance());

            response.setDescription(entry.getDescription());

            response.setCreatedAt(entry.getCreatedAt());

            responses.add(response);
        }
        return responses;
    }


    }