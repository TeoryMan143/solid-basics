package com.example.checkout.notify;

public interface EmailSender {
    void sendEmail(String to, String subject, String body);
}
