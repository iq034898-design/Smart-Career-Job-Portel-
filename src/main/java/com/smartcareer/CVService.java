package com.smartcareer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import jakarta.servlet.http.Part;

/*
 * CV SERVICE - CV verification aur skill analysis ka logic.
 * Allowed types / max size change karna ho yahan se karein.
 */
public class CVService {

    public static final String VERIFIED = "Verified";
    public static final String REJECTED = "Rejected";
    public static final long MAX_CV_SIZE = 10L * 1024 * 1024;

    /*
     * CV VERIFICATION: file name, size, extension aur file signature (magic bytes)
     * check karke Verified ya Rejected return karta hai.
     */
    public String verifyCV(Part filePart) throws IOException {
        if (filePart == null) {
            return REJECTED;
        }
        String submitted = filePart.getSubmittedFileName();
        if (submitted == null || submitted.trim().isEmpty()) {
            return REJECTED;
        }

        String fileName = new File(submitted).getName();
        String lower = fileName.toLowerCase(Locale.ROOT);
        long size = filePart.getSize();

        if (size <= 0 || size > MAX_CV_SIZE) {
            return REJECTED;
        }
        boolean isPdf = lower.endsWith(".pdf");
        boolean isDoc = lower.endsWith(".doc");
        boolean isDocx = lower.endsWith(".docx");
        if (!isPdf && !isDoc && !isDocx) {
            return REJECTED;
        }

        byte[] header = new byte[4];
        int read;
        try (InputStream in = filePart.getInputStream()) {
            read = in.read(header);
        }
        if (read < 4) {
            return REJECTED;
        }

        if (isPdf && !(header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F')) {
            return REJECTED;
        }
        if (isDocx && !(header[0] == 'P' && header[1] == 'K')) {
            return REJECTED;
        }
        if (isDoc && !((header[0] & 0xFF) == 0xD0 && (header[1] & 0xFF) == 0xCF
                && (header[2] & 0xFF) == 0x11 && (header[3] & 0xFF) == 0xE0)) {
            return REJECTED;
        }

        PortalLogger.getInstance().log("CV verified: " + fileName + " (" + size + " bytes)");
        return VERIFIED;
    }

    /* CV ANALYSIS: candidate ki profile skills count karta hai (analysis summary ke liye) */
    public int analyzeSkills(String skills) {
        if (skills == null || skills.trim().isEmpty()) {
            return 0;
        }
        String[] parts = skills.split("[,\\s;/|]+");
        int count = 0;
        for (String part : parts) {
            if (!part.trim().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /* Recommendation Module: JobService ki matching use karta hai */
    public List<JobService.Match> recommendJobs(String candidateSkills, List<Object[]> jobs, int limit) {
        return new JobService().recommendJobs(candidateSkills, jobs, limit);
    }
}
