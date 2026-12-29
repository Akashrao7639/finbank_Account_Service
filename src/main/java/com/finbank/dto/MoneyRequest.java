package com.finbank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MoneyRequest {


    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01",
            message = "Amount must be positive")
    @Digits(integer = 17, fraction = 2)
    private BigDecimal amount;



}
