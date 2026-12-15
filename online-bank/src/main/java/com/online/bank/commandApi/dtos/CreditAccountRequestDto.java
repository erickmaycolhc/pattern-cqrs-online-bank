package com.online.bank.commandApi.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditAccountRequestDto {

    private String accountId;

    private String currency;

    private BigDecimal amount;
}
