package com.deathmotion.antihealthindicator;

public interface Sender {

    boolean hasPermission(String permission);

    void sendMessage(String message);
}
