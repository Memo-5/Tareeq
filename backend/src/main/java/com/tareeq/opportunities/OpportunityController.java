package com.tareeq.opportunities;

import com.tareeq.auth.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Global and regional market opportunity endpoints matched to learner circumstances.
 */
@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityMatcherService matcherService;

    public OpportunityController(OpportunityMatcherService matcherService) {
        this.matcherService = matcherService;
    }

    @GetMapping
    public List<OpportunityMatcherService.OpportunityView> listPublic(
            @RequestParam(required = false) String fieldSlug) {
        return matcherService.listAll(fieldSlug);
    }

    @GetMapping("/personalized")
    public List<OpportunityMatcherService.OpportunityView> personalized(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String fieldSlug) {
        return matcherService.matchForUser(user, fieldSlug);
    }
}
