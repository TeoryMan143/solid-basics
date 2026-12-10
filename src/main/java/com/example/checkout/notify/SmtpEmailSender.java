package com.example.checkout.notify;

public class SmtpEmailSender implements EmailSender {
    @Override
    public void sendEmail(String to, String subject, String body) {
        System.out.println("[EMAIL] to " + to + ": " + subject + " | " + body);
    }
}
