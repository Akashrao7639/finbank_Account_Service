package com.finbank.service;

import com.finbank.dto.AccountRequest;
import com.finbank.dto.AccountResponse;
import com.finbank.dto.BalanceResponse;
import com.finbank.dto.MoneyRequest;

import java.util.List;

public interface AccountService {

    // Account Methods

    AccountResponse createAccount(AccountRequest accountRequest);

    AccountResponse getAccountById(Long accountId);

    List<AccountResponse> getAccountByCustomerId(Long customerId);


   // Transaction Methods

    public BalanceResponse deposit(Long accountId, MoneyRequest request);

    public BalanceResponse withdraw(Long accountId, MoneyRequest request);

    public BalanceResponse getBalance(Long accountId);



}
