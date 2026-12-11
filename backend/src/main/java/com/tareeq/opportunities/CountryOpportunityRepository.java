package com.tareeq.opportunities;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CountryOpportunityRepository extends JpaRepository<CountryOpportunity, Long> {
    List<CountryOpportunity> findByFieldSlugOrderByDemandScoreDesc(String slug);
    List<CountryOpportunity> findAllByOrderByDemandScoreDesc();
}
