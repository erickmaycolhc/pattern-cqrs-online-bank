package com.online.bank.commandApi.commands;

import lombok.Getter;
import org.axonframework.modelling.annotation.TargetEntityId;

public class BaseCommand <T>{

    @Getter
    @TargetEntityId
    private T id;

    public BaseCommand(T id) {
        this.id = id;
    }
}
