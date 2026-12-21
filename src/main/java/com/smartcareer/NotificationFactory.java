package com.smartcareer;

/*
 * FACTORY PATTERN - notification type ke hisab se object banata hai.
 * Naya type add karna ho to createNotification() me ek aur if lagayein.
 */
public final class NotificationFactory {

    private NotificationFactory() {
    }

    public static Notification createNotification(String type, String recipient, String message) {
        if ("sms".equalsIgnoreCase(type)) {
            return new SmsNotification(recipient, message);
        }
        return new EmailNotification(recipient, message);
    }
}
