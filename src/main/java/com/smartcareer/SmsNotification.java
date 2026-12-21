package com.smartcareer;

/*
 * SMS NOTIFICATION - Notification interface ka implementation.
 * Demo me SMS console/log me jata hai; real SMS gateway yahan se connect hoga.
 */
public class SmsNotification implements Notification {

    private final String recipient;
    private final String message;

    public SmsNotification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    @Override
    public String send() {
        String result = "SMS notification sent to " + recipient;
        PortalLogger.getInstance().log(result + " | " + message);
        return result;
    }
}
