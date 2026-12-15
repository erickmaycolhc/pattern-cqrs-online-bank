package com.online.bank.query.dto;

import com.online.bank.commandApi.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccountWatchEvent {

    private Instant instant;

    private String accountId;

    private BigDecimal currentBalance;

    private TransactionType type;

    private BigDecimal transactionAmount;
}
