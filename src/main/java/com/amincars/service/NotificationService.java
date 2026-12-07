package com.amincars.service;

import com.amincars.domain.notification.Notification;
import com.amincars.notifications.EmailNotificationSender;
import com.amincars.notifications.SmsNotificationSender;
import com.amincars.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final EmailNotificationSender emailSender;
    private final SmsNotificationSender smsSender;

    public NotificationService(NotificationRepository repository, EmailNotificationSender emailSender,
                               SmsNotificationSender smsSender) {
        this.repository = repository;
        this.emailSender = emailSender;
        this.smsSender = smsSender;
    }

    @Transactional
    public void notifyEmail(String recipient, String subject, String body) {
        Notification n = new Notification(recipient, "EMAIL", subject, body);
        try {
            emailSender.send(recipient, subject, body);
            n.markSent();
        } catch (Exception e) {
            n.markFailed();
        }
        repository.save(n);
    }

    @Transactional
    public void notifySms(String recipient, String body) {
        Notification n = new Notification(recipient, "SMS", "SMS", body);
        try {
            smsSender.send(recipient, "SMS", body);
            n.markSent();
        } catch (Exception e) {
            n.markFailed();
        }
        repository.save(n);
    }
}
