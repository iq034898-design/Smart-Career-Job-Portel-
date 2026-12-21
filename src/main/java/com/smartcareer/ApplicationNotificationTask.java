package com.smartcareer;

/*
 * MULTITHREADING - Thread 1: Job apply hone ke baad notification bhejna.
 * NotificationFactory ka use karke Email/SMS object banata hai aur send() chalata hai.
 * Thread class nahi balkay Runnable implement kiya gaya hai taake Java Thread me pass ho sakay.
 */
public class ApplicationNotificationTask implements Runnable {

    private final String type;
    private final String recipient;
    private final String message;

    public ApplicationNotificationTask(String type, String recipient, String message) {
        this.type = type;
        this.recipient = recipient;
        this.message = message;
    }

    @Override
    public void run() {
        // FACTORY PATTERN: sahi notification object yahan se milta hai
        Notification notification = NotificationFactory.createNotification(type, recipient, message);
        notification.send();
    }
}
