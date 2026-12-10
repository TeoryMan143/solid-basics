package com.example.checkout.notify;

// All the ways we can contact a customer
public interface NotificationChannel {
    void sendEmail(String to, String subject, String body);
    void sendSms(String phone, String text);
    void sendPush(String deviceId, String text);
    void sendSlack(String channel, String text);
}
