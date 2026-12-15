package com.online.bank.commandApi.events;

import lombok.Getter;

import java.math.BigDecimal;

public class AccountCreditEvent extends BaseEvent<String>{

    @Getter
    private String currency;

    @Getter
    private BigDecimal amount;

    public AccountCreditEvent(String id, String currency, BigDecimal amount) {
        super(id);
        this.currency = currency;
        this.amount = amount;
    }
}
