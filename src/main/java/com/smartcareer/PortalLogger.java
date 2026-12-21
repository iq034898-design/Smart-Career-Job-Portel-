package com.smartcareer;

/*
 * SINGLETON PATTERN - poori application me sirf ek logger instance hota hai.
 * Log ka format badalna ho to log() method change karein.
 */
public final class PortalLogger {

    private static final PortalLogger INSTANCE = new PortalLogger();

    private PortalLogger() {
    }

    public static PortalLogger getInstance() {
        return INSTANCE;
    }

    // SYNCHRONIZED: multiple threads ek waqt me log() call karein to output mix na ho
    public synchronized void log(String message) {
        System.out.println("[SmartCareer] " + message);
    }

    public synchronized void log(String message, Throwable error) {
        System.err.println("[SmartCareer] " + message);
        if (error != null) {
            error.printStackTrace();
        }
    }
}
