package com.example.checkout.notify;

public interface SmsSender {
    void sendSms(String phone, String text);
}
