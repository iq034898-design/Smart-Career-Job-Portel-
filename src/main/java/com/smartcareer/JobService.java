package com.smartcareer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/*
 * JOB SERVICE - job search, apply aur skill-matching recommendation ka logic.
 * Matching rule change karna ho to matchScore() / tokenize() edit karein.
 */
public class JobService {

    public static final int APPLY_OK = 0;
    public static final int APPLY_ALREADY = 1;
    public static final int APPLY_CLOSED = 2;

    /* Recommendation result: job row + match percentage */
    public static class Match {
        private final Object[] job;
        private final int score;

        public Match(Object[] job, int score) {
            this.job = job;
            this.score = score;
        }

        public Object[] getJob() {
            return job;
        }

        public int getScore() {
            return score;
        }
    }

    public List<Object[]> searchJobs(List<Object[]> jobs, String keyword) {
        List<Object[]> result = new ArrayList<Object[]>();
        String q = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        for (Object[] job : jobs) {
            if (q.isEmpty() || job[1].toString().toLowerCase(Locale.ROOT).contains(q)
                    || job[2].toString().toLowerCase(Locale.ROOT).contains(q)
                    || job[3].toString().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(job);
            }
        }
        return result;
    }

    public int applyForJob(Connection con, int jobId, int seekerId) throws SQLException {
        try (PreparedStatement check = con.prepareStatement(
                "SELECT 1 FROM job_applications WHERE job_id = ? AND seeker_id = ?")) {
            check.setInt(1, jobId);
            check.setInt(2, seekerId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return APPLY_ALREADY;
                }
            }
        }

        try (PreparedStatement job = con.prepareStatement(
                "SELECT 1 FROM jobs WHERE id = ? AND status = 'Active'")) {
            job.setInt(1, jobId);
            try (ResultSet rs = job.executeQuery()) {
                if (!rs.next()) {
                    return APPLY_CLOSED;
                }
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO job_applications (job_id, seeker_id, status) VALUES (?, ?, 'Pending')")) {
            ps.setInt(1, jobId);
            ps.setInt(2, seekerId);
            ps.executeUpdate();
        }
        return APPLY_OK;
    }

    /*
     * SKILL MATCHING: candidate ki skills ko job ki required skills se compare karta hai.
     * Match % = matched skills / required skills * 100
     */
    public int matchScore(String candidateSkills, String requiredSkills) {
        Set<String> required = tokenize(requiredSkills);
        if (required.isEmpty()) {
            return 0;
        }
        Set<String> have = tokenize(candidateSkills);
        int matched = 0;
        for (String skill : required) {
            if (have.contains(skill)) {
                matched++;
            }
        }
        return (int) Math.round(matched * 100.0 / required.size());
    }

    public List<Match> recommendJobs(String candidateSkills, List<Object[]> jobs, int limit) {
        List<Match> matches = new ArrayList<Match>();
        for (Object[] job : jobs) {
            String required = job.length > 9 && job[9] != null ? job[9].toString() : "";
            int score = matchScore(candidateSkills, required);
            if (score > 0) {
                matches.add(new Match(job, score));
            }
        }
        matches.sort(new Comparator<Match>() {
            @Override
            public int compare(Match a, Match b) {
                return Integer.compare(b.getScore(), a.getScore());
            }
        });
        if (matches.size() > limit) {
            return new ArrayList<Match>(matches.subList(0, limit));
        }
        return matches;
    }

    private static Set<String> tokenize(String skills) {
        Set<String> tokens = new HashSet<String>();
        if (skills == null) {
            return tokens;
        }
        String[] parts = skills.toLowerCase(Locale.ROOT).split("[,\\s;/|]+");
        for (String part : parts) {
            String token = part.trim();
            if (!token.isEmpty()) {
                tokens.add(token);
            }
        }
        return tokens;
    }
}
