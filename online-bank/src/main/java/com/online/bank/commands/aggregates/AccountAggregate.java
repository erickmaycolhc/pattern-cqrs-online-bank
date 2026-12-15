package com.online.bank.commands.aggregates;

import com.online.bank.commandApi.commands.CreateAccountCommand;
import com.online.bank.commandApi.commands.CreditAccountCommand;
import com.online.bank.commandApi.commands.DebitAccountCommand;
import com.online.bank.commandApi.enums.AccountStatus;
import com.online.bank.commandApi.events.AccountCreatedEvent;
import com.online.bank.commandApi.events.AccountCreditEvent;
import com.online.bank.commandApi.events.AccountDebitEvent;
import com.online.bank.commandApi.exceptions.InsufficientBalanceException;
import com.online.bank.commandApi.exceptions.InvalidAmountException;
import com.online.bank.commandApi.exceptions.NegativeInitialBalanceException;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventsourcing.annotation.EventSourcingHandler;
import org.axonframework.eventsourcing.annotation.reflection.EntityCreator;
import org.axonframework.extension.spring.stereotype.EventSourced;
import org.axonframework.messaging.commandhandling.annotation.CommandHandler;
import org.axonframework.messaging.eventhandling.gateway.EventAppender;

import java.math.BigDecimal;

@EventSourced(tagKey = "accountId")
@Slf4j
public class AccountAggregate {

    private String accountId;

    private String currency;

    private BigDecimal balance;

    private AccountStatus accountStatus;


    @EntityCreator
    public AccountAggregate(){}

    @CommandHandler
    public static void handleCreateAccount(CreateAccountCommand command, EventAppender eventAppender){
        log.info("CreateAccountCommand received");

        if(command.getInitialBalance().compareTo(BigDecimal.ZERO) < 0){
            throw new NegativeInitialBalanceException("Error, a negative balance is not allowed");
        }

        eventAppender.append(new AccountCreatedEvent(
                command.getId(),
                command.getCurrency(),
                command.getInitialBalance(),
                AccountStatus.CREATED
        ));
    }

    @EventSourcingHandler
    public void onAccountCreated (AccountCreatedEvent event){
        log.info("AccountCreatedEvent received");

        this.accountId = event.getId();
        this.currency  = event.getCurrency();
        this.balance   = event.getBalance();
        this.accountStatus = event.getStatus();
    }


    @CommandHandler
    public void handleCreditAccount(CreditAccountCommand command, EventAppender eventAppender){
        log.info("CreditAccountCommand received");

        if(command.getAmount().compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("The amount must be greater than zero");
        }

        eventAppender.append(new AccountCreditEvent(
                command.getId(),
                command.getCurrency(),
                command.getAmount()
        ));
    }

    @EventSourcingHandler
    public void onAccountCredit (AccountCreditEvent event){
        log.info("AccountCreditEvent received");

        this.balance = this.balance.add(event.getAmount());
    }


    @CommandHandler
    public void handleDebitAccount(DebitAccountCommand command, EventAppender eventAppender){
        log.info("DebitAccountCommand received");

        if(command.getAmount().compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("The amount must be greater than zero");
        }

        if(command.getAmount().compareTo(this.balance) > 0){
            throw new InsufficientBalanceException("insufficient balance");
        }

        eventAppender.append(new AccountDebitEvent(
                command.getId(),
                command.getCurrency(),
                command.getAmount()
        ));
    }

    @EventSourcingHandler
    public void onDebitEvent (AccountDebitEvent event){
        log.info("AccountDebitEvent received");

        this.balance = this.balance.subtract(event.getAmount());
    }

}
