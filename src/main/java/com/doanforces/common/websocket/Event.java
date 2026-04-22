package com.doanforces.common.websocket;

import com.doanforces.common.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
public class Event<T> {
    EventType type;
    T payload;
}
