package com.finbank.dto;

import com.finbank.enums.EntryType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LedgerResponse {

    private Long ledgerId;

    private String referenceId;

    private Long accountId;

    private EntryType entryType;

    private BigDecimal amount;

    private BigDecimal openingBalance;

    private BigDecimal closingBalance;

    private String description;

    private LocalDateTime createdAt;
}
