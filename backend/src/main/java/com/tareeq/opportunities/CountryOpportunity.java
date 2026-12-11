package com.tareeq.opportunities;

import com.tareeq.career.CareerField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "country_opportunities")
public class CountryOpportunity {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    private CareerField field;

    @Column(name = "country_code", nullable = false, length = 15)
    private String countryCode;

    @Column(name = "country_name_en", nullable = false, length = 100)
    private String countryNameEn;

    @Column(name = "country_name_ar", nullable = false, length = 100)
    private String countryNameAr;

    @Column(name = "demand_level", nullable = false, length = 30)
    private String demandLevel;

    @Column(name = "demand_score", nullable = false)
    private Integer demandScore;

    @Column(name = "entry_salary_usd_range", nullable = false, length = 80)
    private String entrySalaryUsdRange;

    @Column(name = "mid_salary_usd_range", nullable = false, length = 80)
    private String midSalaryUsdRange;

    @Column(name = "visa_accessibility", nullable = false, length = 30)
    private String visaAccessibility;

    @Column(name = "requires_bachelors", nullable = false)
    private boolean requiresBachelors;

    @Column(name = "remote_friendly", nullable = false)
    private boolean remoteFriendly;

    @Column(name = "ideal_max_age")
    private Integer idealMaxAge;

    @Column(name = "min_english_level", nullable = false, length = 30)
    private String minEnglishLevel;

    @Column(name = "top_hiring_skills", nullable = false, length = 300)
    private String topHiringSkills;

    @Column(name = "market_summary_en", nullable = false, columnDefinition = "TEXT")
    private String marketSummaryEn;

    @Column(name = "market_summary_ar", nullable = false, columnDefinition = "TEXT")
    private String marketSummaryAr;

    @Column(name = "pathway_tip_en", nullable = false, columnDefinition = "TEXT")
    private String pathwayTipEn;

    @Column(name = "pathway_tip_ar", nullable = false, columnDefinition = "TEXT")
    private String pathwayTipAr;

    public Long getId() { return id; }
    public CareerField getField() { return field; }
    public String getCountryCode() { return countryCode; }
    public String getCountryNameEn() { return countryNameEn; }
    public String getCountryNameAr() { return countryNameAr; }
    public String getDemandLevel() { return demandLevel; }
    public Integer getDemandScore() { return demandScore; }
    public String getEntrySalaryUsdRange() { return entrySalaryUsdRange; }
    public String getMidSalaryUsdRange() { return midSalaryUsdRange; }
    public String getVisaAccessibility() { return visaAccessibility; }
    public boolean isRequiresBachelors() { return requiresBachelors; }
    public boolean isRemoteFriendly() { return remoteFriendly; }
    public Integer getIdealMaxAge() { return idealMaxAge; }
    public String getMinEnglishLevel() { return minEnglishLevel; }
    public String getTopHiringSkills() { return topHiringSkills; }
    public String getMarketSummaryEn() { return marketSummaryEn; }
    public String getMarketSummaryAr() { return marketSummaryAr; }
    public String getPathwayTipEn() { return pathwayTipEn; }
    public String getPathwayTipAr() { return pathwayTipAr; }
}
