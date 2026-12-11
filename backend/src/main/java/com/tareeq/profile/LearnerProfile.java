package com.tareeq.profile;

import com.tareeq.auth.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Captures the learner's academic, professional, age, time, budget, and geographic circumstances.
 */
@Entity
@Table(name = "learner_profiles")
public class LearnerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "country_code", nullable = false, length = 10)
    private String countryCode;

    @Column(length = 120)
    private String city;

    @Column(name = "education_level", nullable = false, length = 50)
    private String educationLevel;

    @Column(name = "academic_major", length = 150)
    private String academicMajor;

    @Column(name = "years_of_experience", nullable = false)
    private Integer yearsOfExperience = 0;

    @Column(name = "current_job_title", length = 150)
    private String currentRole;

    @Column(name = "prior_skills", columnDefinition = "TEXT")
    private String priorSkills;

    @Column(name = "weekly_hours_available", nullable = false)
    private Integer weeklyHoursAvailable;

    @Column(name = "budget_level", nullable = false, length = 30)
    private String budgetLevel;

    @Column(name = "primary_goal", nullable = false, length = 50)
    private String primaryGoal;

    @Column(name = "preferred_resource_types", nullable = false)
    private String preferredResourceTypes;

    @Column(name = "preferred_language", nullable = false, length = 10)
    private String preferredLanguage = "ar";

    @Column(name = "relocation_willingness", nullable = false, length = 30)
    private String relocationWillingness = "OPEN";

    @Column(name = "english_proficiency", nullable = false, length = 30)
    private String englishProficiency = "INTERMEDIATE";

    @Column(name = "bio_notes", columnDefinition = "TEXT")
    private String bioNotes;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    void touch() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getAcademicMajor() { return academicMajor; }
    public void setAcademicMajor(String academicMajor) { this.academicMajor = academicMajor; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public String getCurrentRole() { return currentRole; }
    public void setCurrentRole(String currentRole) { this.currentRole = currentRole; }
    public String getPriorSkills() { return priorSkills; }
    public void setPriorSkills(String priorSkills) { this.priorSkills = priorSkills; }
    public Integer getWeeklyHoursAvailable() { return weeklyHoursAvailable; }
    public void setWeeklyHoursAvailable(Integer weeklyHoursAvailable) { this.weeklyHoursAvailable = weeklyHoursAvailable; }
    public String getBudgetLevel() { return budgetLevel; }
    public void setBudgetLevel(String budgetLevel) { this.budgetLevel = budgetLevel; }
    public String getPrimaryGoal() { return primaryGoal; }
    public void setPrimaryGoal(String primaryGoal) { this.primaryGoal = primaryGoal; }
    public String getPreferredResourceTypes() { return preferredResourceTypes; }
    public void setPreferredResourceTypes(String preferredResourceTypes) { this.preferredResourceTypes = preferredResourceTypes; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public String getRelocationWillingness() { return relocationWillingness; }
    public void setRelocationWillingness(String relocationWillingness) { this.relocationWillingness = relocationWillingness; }
    public String getEnglishProficiency() { return englishProficiency; }
    public void setEnglishProficiency(String englishProficiency) { this.englishProficiency = englishProficiency; }
    public String getBioNotes() { return bioNotes; }
    public void setBioNotes(String bioNotes) { this.bioNotes = bioNotes; }
    public Instant getUpdatedAt() { return updatedAt; }
}
