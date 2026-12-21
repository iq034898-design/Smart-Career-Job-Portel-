package com.smartcareer;

/*
 * MULTITHREADING - Thread 2: Job apply hone ka record log karna.
 * PortalLogger (Singleton) shared resource hai, is liye log() method synchronized hai
 * taake multiple threads ki output mix na ho.
 */
public class ApplicationLoggerTask implements Runnable {

    private final String message;

    public ApplicationLoggerTask(String message) {
        this.message = message;
    }

    @Override
    public void run() {
        // SINGLETON PATTERN: poori app me ek hi logger instance
        PortalLogger.getInstance().log(message);
    }
}
