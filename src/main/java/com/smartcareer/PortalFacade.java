package com.smartcareer;

import java.sql.Connection;
import java.sql.SQLException;

/*
 * FACADE PATTERN - multi-step workflows ko ek simple method me wrap karta hai.
 * Apply + notification + logging ka sara sequence yahan se chalta hai.
 */
public class PortalFacade {

    private final JobService jobService = new JobService();
    private final CVService cvService = new CVService();

    public Candidate prepareCareerProfile(Candidate candidate) {
        if (candidate == null) {
            return null;
        }
        candidate.setName(trim(candidate.getName()));
        candidate.setSkills(trim(candidate.getSkills()));
        candidate.setEducation(trim(candidate.getEducation()));
        candidate.setExperience(trim(candidate.getExperience()));

        int skillCount = cvService.analyzeSkills(candidate.getSkills());
        PortalLogger.getInstance().log("Career profile prepared for " + candidate.getEmail()
                + " with " + skillCount + " skill(s)");
        return candidate;
    }

    public int applyAndNotify(Connection con, Candidate candidate, int jobId) throws SQLException {
        int result = jobService.applyForJob(con, jobId, candidate.getId());
        if (result == JobService.APPLY_OK) {
            /* MULTITHREADING: apply ke baad 2 kaam parallel kiye hain
             *  Thread 1 -> Email notification bhejna
             *  Thread 2 -> Log entry likhna
             * Dono threads start() hain phir join() se wait kiya gaya hai taka
             * redirect se pehle dono tasks complete ho jayen.
             */
            Runnable notificationTask = new ApplicationNotificationTask(
                    "email", candidate.getEmail(), "Your application was submitted successfully.");
            Runnable loggerTask = new ApplicationLoggerTask(
                    "Job #" + jobId + " application submitted by candidate #" + candidate.getId());

            Thread thread1 = new Thread(notificationTask);
            Thread thread2 = new Thread(loggerTask);

            thread1.start();
            thread2.start();

            try {
                thread1.join();
                thread2.join();
            } catch (InterruptedException e) {
                // Agar thread interrupt ho to current thread ko bhi interrupt mark karein
                Thread.currentThread().interrupt();
                PortalLogger.getInstance().log("Notification/log thread interrupted", e);
            }
        }
        return result;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
