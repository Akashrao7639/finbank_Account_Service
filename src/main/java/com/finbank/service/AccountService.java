package com.finbank.service;

import com.finbank.dto.*;

import java.util.List;

public interface AccountService {

    /// Account Methods

    AccountResponse createAccount(AccountRequest accountRequest);

    AccountResponse getAccountById(Long accountId);

    List<AccountResponse> getAccountByCustomerId(Long customerId);


   /// Transaction Methods

    public BalanceResponse deposit(Long accountId, MoneyRequest request);

    public BalanceResponse withdraw(Long accountId, MoneyRequest request);

    public BalanceResponse getBalance(Long accountId);

  /// LedgerHistory Method

    List<LedgerResponse> getLedgerHistory(Long accountId);

}
