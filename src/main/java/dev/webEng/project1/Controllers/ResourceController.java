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
import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.MaintenanceResponse;
import dev.webEng.project1.DTO.ResourceDeleteResponse;
import dev.webEng.project1.DTO.ResourceDetailResponse;
import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.DTO.ResourceStatusRequest;
import dev.webEng.project1.DTO.ResourceUpdateRequest;
import dev.webEng.project1.DTO.ResourceUtilizationResponse;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.security.WebUserDetails;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceAdminService resourceAdminService;
    private final ResourceImageService resourceImageService;
    private final ReservationAdminService reservationAdminService;

    public ResourceController(ResourceAdminService resourceAdminService,
                              ResourceImageService resourceImageService,
                              ReservationAdminService reservationAdminService) {
        this.resourceAdminService = resourceAdminService;
        this.resourceImageService = resourceImageService;
        this.reservationAdminService = reservationAdminService;
    }

    @GetMapping("/admin")
    public ResponseEntity<List<ResourceDetailResponse>> getManagedResources(
            @AuthenticationPrincipal WebUserDetails principal,
            ResourceSearchCriteria criteria) {
        List<ResourceDetailResponse> resources = resourceAdminService
                .getResources(principal.getUser(), criteria)
                .stream()
                .map(ResourceDetailResponse::from)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/admin/{resourceId}")
    public ResponseEntity<ResourceDetailResponse> getManagedResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        Resource resource = resourceAdminService.getResource(principal.getUser(), resourceId);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @GetMapping("/admin/{resourceId}/reservations")
    public ResponseEntity<List<LabAdminReservationResponse>> getReservationHistory(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        List<LabAdminReservationResponse> history = resourceAdminService
                .getReservationHistory(principal.getUser(), resourceId)
                .stream()
                .map(LabAdminReservationResponse::from)
                .toList();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/admin/{resourceId}/utilization")
    public ResponseEntity<ResourceUtilizationResponse> getUtilization(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        return ResponseEntity.ok(resourceAdminService.getUtilization(principal.getUser(), resourceId));
    }

    @PostMapping
    public ResponseEntity<ResourceDetailResponse> createResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @Valid @RequestBody ResourceRequest request) {
        Resource resource = resourceAdminService.createResource(principal.getUser(), request);
        return ResponseEntity.created(URI.create("/api/resources/admin/" + resource.getId()))
                .body(ResourceDetailResponse.from(resource));
    }

    @PatchMapping("/{resourceId}")
    public ResponseEntity<ResourceDetailResponse> updateResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody ResourceUpdateRequest request) {
        Resource resource = resourceAdminService.updateResource(principal.getUser(), resourceId, request);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @PatchMapping("/{resourceId}/status")
    public ResponseEntity<ResourceDetailResponse> changeStatus(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody ResourceStatusRequest request) {
        Resource resource = resourceAdminService.changeStatus(
                principal.getUser(), resourceId, request.status());
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @PostMapping(value = "/{resourceId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResourceDetailResponse> uploadImage(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @RequestParam("file") MultipartFile file) {
        Resource resource = resourceImageService.upload(principal.getUser(), resourceId, file);
        return ResponseEntity.ok(ResourceDetailResponse.from(resource));
    }

    @DeleteMapping("/{resourceId}")
    public ResponseEntity<ResourceDeleteResponse> deleteResource(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        ResourceAdminService.DeleteOutcome outcome =
                resourceAdminService.deleteResource(principal.getUser(), resourceId);
        if (outcome == ResourceAdminService.DeleteOutcome.DELETED) {
            resourceImageService.deleteStoredImage(resourceId);
            return ResponseEntity.ok(new ResourceDeleteResponse(
                    resourceId, "DELETED", "The resource was deleted"));
        }
        return ResponseEntity.ok(new ResourceDeleteResponse(
                resourceId,
                "DEACTIVATED",
                "The resource has reservations or maintenance, so it was set to INACTIVE"));
    }

    @PostMapping("/{resourceId}/maintenance")
    public ResponseEntity<MaintenanceResponse> scheduleMaintenance(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @Valid @RequestBody MaintenanceRequest request) {
        MaintenanceSchedule maintenance = reservationAdminService.scheduleMaintenance(
                principal.getUser(), resourceId, request);
        return ResponseEntity.created(URI.create(
                "/api/resources/" + resourceId + "/maintenance"))
                .body(MaintenanceResponse.from(maintenance));
    }

    @GetMapping("/{resourceId}/maintenance")
    public ResponseEntity<List<MaintenanceResponse>> getMaintenance(
            @AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId) {
        List<MaintenanceResponse> maintenance = reservationAdminService
                .getMaintenance(principal.getUser(), resourceId)
                .stream()
                .map(MaintenanceResponse::from)
                .toList();
        return ResponseEntity.ok(maintenance);
    }
}
