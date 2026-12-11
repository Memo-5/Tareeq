package com.tareeq.roadmap;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "roadmap_steps")
public class RoadmapStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "roadmap_phase_id", nullable = false)
    private RoadmapPhase roadmapPhase;

    @Column(name = "curriculum_step_id")
    private Long curriculumStepId;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(name = "title_en", nullable = false, length = 200)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 200)
    private String titleAr;

    @Column(name = "description_en", nullable = false, columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "description_ar", nullable = false, columnDefinition = "TEXT")
    private String descriptionAr;

    @Column(name = "action_checklist_en", nullable = false, columnDefinition = "TEXT")
    private String actionChecklistEn;

    @Column(name = "action_checklist_ar", nullable = false, columnDefinition = "TEXT")
    private String actionChecklistAr;

    @Column(name = "estimated_hours", nullable = false)
    private Integer estimatedHours;

    @Column(name = "skill_tag", nullable = false, length = 80)
    private String skillTag;

    @Column(nullable = false, length = 30)
    private String status = "NOT_STARTED";

    @Column(name = "fast_tracked", nullable = false)
    private boolean fastTracked;

    @Column(name = "mentor_tip_en", columnDefinition = "TEXT")
    private String mentorTipEn;

    @Column(name = "mentor_tip_ar", columnDefinition = "TEXT")
    private String mentorTipAr;

    @Column(name = "user_notes", columnDefinition = "TEXT")
    private String userNotes;

    @Column(name = "completed_at")
    private Instant completedAt;

    public Long getId() { return id; }
    public RoadmapPhase getRoadmapPhase() { return roadmapPhase; }
    public void setRoadmapPhase(RoadmapPhase roadmapPhase) { this.roadmapPhase = roadmapPhase; }
    public Long getCurriculumStepId() { return curriculumStepId; }
    public void setCurriculumStepId(Long curriculumStepId) { this.curriculumStepId = curriculumStepId; }
    public Integer getStepOrder() { return stepOrder; }
    public void setStepOrder(Integer stepOrder) { this.stepOrder = stepOrder; }
    public String getTitleEn() { return titleEn; }
    public void setTitleEn(String titleEn) { this.titleEn = titleEn; }
    public String getTitleAr() { return titleAr; }
    public void setTitleAr(String titleAr) { this.titleAr = titleAr; }
    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }
    public String getDescriptionAr() { return descriptionAr; }
    public void setDescriptionAr(String descriptionAr) { this.descriptionAr = descriptionAr; }
    public String getActionChecklistEn() { return actionChecklistEn; }
    public void setActionChecklistEn(String actionChecklistEn) { this.actionChecklistEn = actionChecklistEn; }
    public String getActionChecklistAr() { return actionChecklistAr; }
    public void setActionChecklistAr(String actionChecklistAr) { this.actionChecklistAr = actionChecklistAr; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Integer estimatedHours) { this.estimatedHours = estimatedHours; }
    public String getSkillTag() { return skillTag; }
    public void setSkillTag(String skillTag) { this.skillTag = skillTag; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isFastTracked() { return fastTracked; }
    public void setFastTracked(boolean fastTracked) { this.fastTracked = fastTracked; }
    public String getMentorTipEn() { return mentorTipEn; }
    public void setMentorTipEn(String mentorTipEn) { this.mentorTipEn = mentorTipEn; }
    public String getMentorTipAr() { return mentorTipAr; }
    public void setMentorTipAr(String mentorTipAr) { this.mentorTipAr = mentorTipAr; }
    public String getUserNotes() { return userNotes; }
    public void setUserNotes(String userNotes) { this.userNotes = userNotes; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
