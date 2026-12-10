package com.example.checkout.notify;

public class SmsNotifier implements NotificationChannel {
    @Override
    public void sendEmail(String to, String subject, String body) {
        throw new UnsupportedOperationException("not an email sender");
    }

    @Override
    public void sendSms(String phone, String text) {
        System.out.println("[SMS] to " + phone + ": " + text);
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
