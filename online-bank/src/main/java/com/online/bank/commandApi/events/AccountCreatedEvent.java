package com.online.bank.commandApi.events;

import com.online.bank.commandApi.enums.AccountStatus;
import lombok.Getter;

import java.math.BigDecimal;

public class AccountCreatedEvent extends BaseEvent<String>{

    @Getter
    private String currency;

    @Getter
    private BigDecimal balance;

    @Getter
    private AccountStatus status;

    public AccountCreatedEvent(String id, String currency, BigDecimal balance, AccountStatus status) {
        super(id);
        this.currency = currency;
        this.balance = balance;
        this.status = status;
    }
}
