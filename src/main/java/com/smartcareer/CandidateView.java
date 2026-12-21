package com.smartcareer;

/*
 * VIEW CLASS (MVC ka V) - candidate ka display name banata hai.
 * Dashboard heading ka text change karna ho to sirf displayCandidate() badlein.
 */
public class CandidateView {

    public String displayCandidate(Candidate candidate) {
        if (candidate == null) {
            return "";
        }
        String name = candidate.getName();
        if (name == null || name.trim().isEmpty()) {
            name = candidate.getEmail();
        }
        return name == null ? "" : name.trim();
    }
}
