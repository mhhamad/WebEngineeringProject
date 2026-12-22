package dev.webEng.project1.DTO;

/** Result of DELETE /api/admin/resources/{id}: outcome is DELETED or DEACTIVATED */
public record ResourceDeleteResponse(Long resourceId, String outcome, String message) {
}
