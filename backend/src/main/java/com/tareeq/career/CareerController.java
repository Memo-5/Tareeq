package com.tareeq.career;

import com.tareeq.auth.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Career field catalog and personalized track recommendation endpoints.
 */
@RestController
@RequestMapping("/api/fields")
public class CareerController {

    private final FieldRecommendationService recommendationService;

    public CareerController(FieldRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping
    public List<CareerDtos.CareerFieldSummary> listFields() {
        return recommendationService.listAllFields();
    }

    @GetMapping("/{slug}")
    public CareerDtos.CareerFieldDetail getField(@PathVariable String slug) {
        return recommendationService.getFieldBySlug(slug);
    }

    @GetMapping("/recommend")
    public List<CareerDtos.FieldRecommendation> recommend(@AuthenticationPrincipal User user) {
        return recommendationService.recommendForUser(user);
    }
}
