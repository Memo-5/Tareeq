package com.tareeq.career;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "curriculum_steps")
public class CurriculumStep {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "phase_id", nullable = false)
    private CurriculumPhase phase;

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

    @Column(name = "skippable_if_known", nullable = false)
    private boolean skippableIfKnown;

    public Long getId() { return id; }
    public CurriculumPhase getPhase() { return phase; }
    public Integer getStepOrder() { return stepOrder; }
    public String getTitleEn() { return titleEn; }
    public String getTitleAr() { return titleAr; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionAr() { return descriptionAr; }
    public String getActionChecklistEn() { return actionChecklistEn; }
    public String getActionChecklistAr() { return actionChecklistAr; }
    public Integer getEstimatedHours() { return estimatedHours; }
    public String getSkillTag() { return skillTag; }
    public boolean isSkippableIfKnown() { return skippableIfKnown; }
}
