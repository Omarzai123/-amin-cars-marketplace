package com.amincars.notifications;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TwilioSmsSender implements com.amincars.notifications.NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(TwilioSmsSender.class);

    private final String fromNumber;

    public TwilioSmsSender(String accountSid, String authToken, String fromNumber) {
        Twilio.init(accountSid, authToken);
        this.fromNumber = fromNumber;
    }

    @Override
    public void send(String recipient, String subject, String body) {
        try {
            Message message = Message.creator(
                    new PhoneNumber(recipient),
                    new PhoneNumber(fromNumber),
                    body
            ).create();
            log.info("SMS sent to {} (sid: {})", maskPhone(recipient), message.getSid());
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", maskPhone(recipient), e.getMessage());
            throw new RuntimeException("SMS delivery failed", e);
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "****";
        return "****" + phone.substring(phone.length() - 4);
    }
}