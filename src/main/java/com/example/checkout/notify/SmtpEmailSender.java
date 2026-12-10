package com.example.checkout.notify;

public class SmtpEmailSender implements NotificationChannel {
    @Override
    public void sendEmail(String to, String subject, String body) {
        System.out.println("[EMAIL] to " + to + ": " + subject + " | " + body);
    }

    @Override
    public void sendSms(String phone, String text) {
        throw new UnsupportedOperationException("not an SMS sender");
    }

    @Override
    public void sendPush(String deviceId, String text) {
        throw new UnsupportedOperationException("not a push sender");
    }

    @Override
    public void sendSlack(String channel, String text) {
        throw new UnsupportedOperationException("not a Slack sender");
    }
}
