package com.smartcareer;

/*
 * EMAIL NOTIFICATION - Notification interface ka implementation.
 * Demo me email console/log me jati hai; real SMTP yahan se connect hoga.
 */
public class EmailNotification implements Notification {

    private final String recipient;
    private final String message;

    public EmailNotification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    @Override
    public String send() {
        String result = "Email notification sent to " + recipient;
        PortalLogger.getInstance().log(result + " | " + message);
        return result;
    }
}
