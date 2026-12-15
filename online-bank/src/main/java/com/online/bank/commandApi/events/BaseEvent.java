package com.online.bank.commandApi.events;

import lombok.Builder;
import lombok.Getter;
import org.axonframework.eventsourcing.annotation.EventTag;

public class BaseEvent<T>{

    @Getter
    @EventTag(key = "accountId")
    private T id;

    public BaseEvent(T id) {
        this.id = id;
    }
}
