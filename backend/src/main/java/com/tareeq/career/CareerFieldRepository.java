package com.tareeq.career;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CareerFieldRepository extends JpaRepository<CareerField, Long> {
    Optional<CareerField> findBySlug(String slug);
}
