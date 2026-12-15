package com.online.bank.commandApi.exceptions;

public class NegativeInitialBalanceException extends RuntimeException{

    public NegativeInitialBalanceException(String message){
        super(message);
    }
}
