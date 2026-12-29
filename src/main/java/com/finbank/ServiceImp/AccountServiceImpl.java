package com.finbank.ServiceImp;

import com.finbank.client.CustomerClient;
import com.finbank.dto.*;
import com.finbank.entity.Account;
import com.finbank.enums.AccountStatus;
import com.finbank.exception.AccountInactiveException;
import com.finbank.exception.AccountNotFoundException;
import com.finbank.exception.InsufficientBalanceException;
import com.finbank.repo.AccountRepository;
import com.finbank.service.AccountService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {


    private final AccountRepository accountRepository;

    private final CustomerClient customerClient;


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


        validateActiveAccount(account);

        BigDecimal updatedBalance = account
                .getBalance()
                .add(request.getAmount());

        account.setBalance(updatedBalance);

        accountRepository.save(account);

        return new BalanceResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getBalance(),
                "Deposit successful");
    }

    @Override
    public BalanceResponse withdraw(Long accountId, MoneyRequest request) {

        Account account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));

        validateActiveAccount(account);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {

            throw new InsufficientBalanceException("Insufficient account balance");
        }

        BigDecimal updatedBalance = account.getBalance()
                .subtract(request.getAmount());

        account.setBalance(updatedBalance);

        accountRepository.save(account);

        return new BalanceResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getBalance(),
                "Withdrawal successful");
    }

    @Override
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



}
