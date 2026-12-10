package com.example.checkout.notify;

public class SmsNotifier implements SmsSender {
    @Override
    public void sendSms(String phone, String text) {
        System.out.println("[SMS] to " + phone + ": " + text);
    }
}
