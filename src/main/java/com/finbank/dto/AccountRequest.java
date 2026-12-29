package com.finbank.dto;

import com.finbank.enums.AccountType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountRequest {

    @NotNull
    @Positive
    private Long customerId;

    @NotNull
    private AccountType accountType;


}
