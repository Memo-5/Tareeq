package com.tareeq.roadmap;

import com.tareeq.auth.User;
import com.tareeq.career.CareerField;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Personalized learning roadmap generated for a learner and a chosen career field.
 */
@Entity
@Table(name = "roadmaps")
public class Roadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    private CareerField field;

    @Column(name = "title_en", nullable = false, length = 200)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 200)
    private String titleAr;

    @Column(name = "mentor_summary_en", nullable = false, columnDefinition = "TEXT")
    private String mentorSummaryEn;

    @Column(name = "mentor_summary_ar", nullable = false, columnDefinition = "TEXT")
    private String mentorSummaryAr;

    @Column(name = "weekly_hours_committed", nullable = false)
    private Integer weeklyHoursCommitted;

    @Column(name = "estimated_total_weeks", nullable = false)
    private Integer estimatedTotalWeeks;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "roadmap", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("phaseOrder ASC")
    private List<RoadmapPhase> phases = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public CareerField getField() { return field; }
    public void setField(CareerField field) { this.field = field; }
    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }
    public String getTitleAr() { return titleAr; }
    public void setTitleAr(String titleAr) { this.titleAr = titleAr; }
    public String getMentorSummaryEn() { return mentorSummaryEn; }
    public void setMentorSummaryEn(String mentorSummaryEn) { this.mentorSummaryEn = mentorSummaryEn; }
    public String getMentorSummaryAr() { return mentorSummaryAr; }
    public void setMentorSummaryAr(String mentorSummaryAr) { this.mentorSummaryAr = mentorSummaryAr; }
    public Integer getWeeklyHoursCommitted() { return weeklyHoursCommitted; }
    public void setWeeklyHoursCommitted(Integer weeklyHoursCommitted) { this.weeklyHoursCommitted = weeklyHoursCommitted; }
    public Integer getEstimatedTotalWeeks() { return estimatedTotalWeeks; }
    public void setEstimatedTotalWeeks(Integer estimatedTotalWeeks) { this.estimatedTotalWeeks = estimatedTotalWeeks; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<RoadmapPhase> getPhases() { return phases; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
