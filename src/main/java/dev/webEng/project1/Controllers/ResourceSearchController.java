package dev.webEng.project1.Controllers;

import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dev.webEng.project1.DTO.ResourceDetailResponse;
import dev.webEng.project1.DTO.ResourceSearchResult;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.Services.ResourceSearchService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;

/**
 * Resource browsing for every logged-in user: search and details.
 * Receives the request, hands it to the service, returns DTOs.
 * It never touches the database itself.
 * Example: GET /api/resources/search?name=lab&minCapacity=20
 */
@RestController
@RequestMapping("/api/resources")
public class ResourceSearchController {

    private final ResourceSearchService searchService;
    private final ResourceImageService imageService;
    private final Environment environment;

    public ResourceSearchController(ResourceSearchService searchService,
                                    ResourceImageService imageService,
                                    Environment environment) {
        this.searchService = searchService;
        this.imageService = imageService;
        this.environment = environment;
    }

    @GetMapping("/search")
    public List<ResourceSearchResult> search(ResourceSearchCriteria criteria,
                                             @RequestParam(required = false) Role role,
                                             Authentication authentication) {
        boolean onlyOneDate = (criteria.getStart() == null) != (criteria.getEnd() == null);
        boolean inverted = criteria.getStart() != null && criteria.getEnd() != null
                && !criteria.getEnd().isAfter(criteria.getStart());
        if (onlyOneDate || inverted) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "start and end must both be given, and end must be after start");
        }
        //TODO edit to the real user form the database @yahya
        //also remove any fake users implentation across the code 
        Role effectiveRole = resolveRole(authentication, role); 
        return searchService.search(criteria, effectiveRole).stream()
                .map(ResourceSearchResult::from)
                .toList();
    }

    /** Details of one resource. A user who may not see it gets 404 (same as "does not exist"). */
    @GetMapping("/{resourceId}")
    public ResourceDetailResponse getResource(@PathVariable Long resourceId,
                                              @RequestParam(required = false) Role role,
                                              Authentication authentication) {
        Role effectiveRole = resolveRole(authentication, role);
        return searchService.findVisible(resourceId, effectiveRole)
                .map(ResourceDetailResponse::from)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
    }

    /** The image of a resource. Same visibility rule as the details: no access = 404. */
    @GetMapping("/{resourceId}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long resourceId,
                                           @RequestParam(required = false) Role role,
                                           Authentication authentication) {
        Role effectiveRole = resolveRole(authentication, role);
        searchService.findVisible(resourceId, effectiveRole)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found with id: " + resourceId));
        ResourceImageService.StoredImage image = imageService.find(resourceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "This resource has no image"));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(image.bytes());
    }

    /**
     * The role comes from the logged-in user (authority ROLE_STUDENT, ROLE_LAB_ADMIN, ...).
     * The ?role= parameter is accepted ONLY with the "local" profile, to test without a login.
     */
    private Role resolveRole(Authentication authentication, Role devRole) {
        if (devRole != null && environment.acceptsProfiles(Profiles.of("local"))) {
            return devRole;
        }
        if (authentication != null) {
            for (Role r : Role.values()) {
                boolean has = authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_" + r.name()));
                if (has) {
                    return r;
                }
            }
        }
        return Role.STUDENT; // safest default
    }
}
