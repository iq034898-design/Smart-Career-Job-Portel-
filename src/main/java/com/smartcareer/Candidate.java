package com.smartcareer;

/*
 * MODEL CLASS (MVC ka M) - candidate ka data hold karta hai.
 * Naya field add karna ho to yahan + CandidateController.updateCandidate() me add karein.
 */
public class Candidate {

    private int id;
    private String name;
    private String email;
    private String skills;
    private String education;
    private String experience;

    public Candidate() {
    }

    public Candidate(int id, String name, String email, String skills, String education, String experience) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.skills = skills;
        this.education = education;
        this.experience = experience;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }
}
