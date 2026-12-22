package dev.webEng.project1.Controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import dev.webEng.project1.DTO.LabAdminReservationResponse;
import dev.webEng.project1.DTO.ResourceDeleteResponse;
import dev.webEng.project1.DTO.ResourceDetailResponse;
import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.DTO.ResourceStatusRequest;
import dev.webEng.project1.DTO.ResourceUpdateRequest;
import dev.webEng.project1.DTO.ResourceUtilizationResponse;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.validation.Valid;

/**
 * Resource management for administrators.
 * The role and department checks are done in ResourceAdminService.
 */
@RestController
@RequestMapping("/api/admin/resources")
public class ResourceAdminController {

    private final ResourceAdminService resourceAdminService;
    private final ResourceImageService resourceImageService;

    public ResourceAdminController(ResourceAdminService resourceAdminService,
                                   ResourceImageService resourceImageService) {
        this.resourceAdminService = resourceAdminService;
        this.resourceImageService = resourceImageService;
    }

    @GetMapping
    public ResponseEntity<List<ResourceDetailResponse>> getResources(
            @AuthenticationPrincipal WebUserDetails principal,
            ResourceSearchCriteria criteria) {
        // Purpose: view all resources (optional filters: name, type, status, location, ...)
        List<ResourceDetailResponse> resources = resourceAdminService
                .getResources(principal.getUser(), criteria)
                .stream()
                .map(ResourceDetailResponse::from)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{resourceId}")
    public ResponseEntity<ResourceDetailResponse> getResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        Resource resource = resourceAdminService.getResource(principal.getUser(), resourceId);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @GetMapping("/{resourceId}/reservations")
    public ResponseEntity<List<LabAdminReservationResponse>> getReservationHistory(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        // Purpose: reservation history of one resource
        List<LabAdminReservationResponse> history = resourceAdminService
                .getReservationHistory(principal.getUser(), resourceId)
                .stream()
                .map(LabAdminReservationResponse::from)
                .toList();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{resourceId}/utilization")
    public ResponseEntity<ResourceUtilizationResponse> getUtilization(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        // Purpose: how much the resource is used
        return ResponseEntity.ok(resourceAdminService.getUtilization(principal.getUser(), resourceId));
    }

    @PostMapping(value = "/{resourceId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResourceDetailResponse> uploadImage(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @RequestParam("file") MultipartFile file) {
        // Purpose: upload the resource image (JPEG or PNG, at most 5MB)
        Resource resource = resourceImageService.upload(principal.getUser(), resourceId, file);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @PostMapping
    public ResponseEntity<ResourceDetailResponse> createResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @Valid @RequestBody ResourceRequest request) {
        // Purpose: create a resource (built by the ResourceFactory)
        Resource resource = resourceAdminService.createResource(principal.getUser(), request);
        return ResponseEntity.created(URI.create("/api/admin/resources/" + resource.getId()))
                .body(ResourceDetailResponse.from(resource));
    }

    @PatchMapping("/{resourceId}")
    public ResponseEntity<ResourceDetailResponse> updateResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody ResourceUpdateRequest request) {
        // Purpose: update only the fields that are sent
        Resource resource = resourceAdminService.updateResource(principal.getUser(), resourceId, request);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @DeleteMapping("/{resourceId}")
    public ResponseEntity<ResourceDeleteResponse> deleteResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        // Purpose: delete the resource. With reservations or maintenance it is only set to INACTIVE.
        ResourceAdminService.DeleteOutcome outcome =
                resourceAdminService.deleteResource(principal.getUser(), resourceId);
        if (outcome == ResourceAdminService.DeleteOutcome.DELETED) {
            resourceImageService.deleteStoredImage(resourceId);
            return ResponseEntity.ok(new ResourceDeleteResponse(resourceId, "DELETED",
                    "The resource was deleted"));
        }
        return ResponseEntity.ok(new ResourceDeleteResponse(resourceId, "DEACTIVATED",
                "The resource has reservations or maintenance, so it was set to INACTIVE and its history is kept"));
    }

    @PatchMapping("/{resourceId}/status")
    public ResponseEntity<ResourceDetailResponse> changeStatus(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody ResourceStatusRequest request) {
        // Purpose: change the resource status
        Resource resource = resourceAdminService.changeStatus(principal.getUser(), resourceId, request.status());
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }
}
