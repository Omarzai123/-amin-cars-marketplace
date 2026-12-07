package com.amincars.notifications;

public interface NotificationSender {
    void send(String recipient, String subject, String body);
}
