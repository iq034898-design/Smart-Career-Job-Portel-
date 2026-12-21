package com.smartcareer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/*
 * CONTROLLER CLASS (MVC ka C) - candidate profile database me save karta hai.
 * Profile ki nayi field add karni ho to updateCandidate() ki SQL update karein.
 */
public class CandidateController {

    private Candidate model;
    private final CandidateView view;

    public CandidateController() {
        this.view = new CandidateView();
    }

    public CandidateController(Candidate model) {
        this();
        this.model = model;
    }

    public void updateCandidate(Connection con, Candidate candidate) throws SQLException {
        String sql = "INSERT INTO seeker_profile (user_id, full_name, skills, education, experience) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), skills = VALUES(skills), "
                   + "education = VALUES(education), experience = VALUES(experience)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, candidate.getId());
            ps.setString(2, trim(candidate.getName()));
            ps.setString(3, trim(candidate.getSkills()));
            ps.setString(4, trim(candidate.getEducation()));
            ps.setString(5, trim(candidate.getExperience()));
            ps.executeUpdate();
        }
        this.model = candidate;
        PortalLogger.getInstance().log("Profile updated for candidate #" + candidate.getId());
    }

    public String showCandidate() {
        return view.displayCandidate(model);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
