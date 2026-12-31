package com.finbank.controller;

import com.finbank.dto.*;
import com.finbank.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/accounts")
public class AccountController {


    private final AccountService accountService;


    @PostMapping
   public ResponseEntity< AccountResponse> createAccount(@RequestBody AccountRequest accountRequest){

     return    ResponseEntity
                .status(HttpStatus.CREATED)
                .body( accountService.createAccount(accountRequest));

    }

    @GetMapping("/{id}")
   public ResponseEntity<AccountResponse> getAccountById(@PathVariable("id") Long accountId){

       return     ResponseEntity.ok(accountService.getAccountById(accountId));
    }


    @GetMapping("/customer/{id}")
   public ResponseEntity<List<AccountResponse>> getAccountByCustomerId(@PathVariable("id") Long customerId){


         return    ResponseEntity
                     .ok(accountService.getAccountByCustomerId(customerId));
    }


    /// Process the Transactions


    @PostMapping("/{id}/deposit")
    public ResponseEntity<BalanceResponse> deposit(@PathVariable Long id, @Valid @RequestBody MoneyRequest request) {

        return ResponseEntity.ok(accountService.deposit(id, request));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<BalanceResponse> withdraw(@PathVariable Long id, @Valid @RequestBody MoneyRequest request) {

        return ResponseEntity.ok(accountService.withdraw(id, request));
    }


    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable Long id) {

        return ResponseEntity.ok(accountService.getBalance(id));
    }

    /// Ledger history Method

    @GetMapping("/{id}/ledger")
    public ResponseEntity<List<LedgerResponse>> getLedgerHistory(@PathVariable Long id) {

        return ResponseEntity.ok(accountService.getLedgerHistory(id));
    }



}
