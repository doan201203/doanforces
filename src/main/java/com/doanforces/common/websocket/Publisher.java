package com.doanforces.common.websocket;

public interface Publisher<T> {

    void publish(T data);
}
