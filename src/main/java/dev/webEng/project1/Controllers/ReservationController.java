package dev.webEng.project1.Controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.webEng.project1.DTO.PasswordChangeRequest;
import dev.webEng.project1.DTO.ProfileUpdateRequest;
import dev.webEng.project1.DTO.ReservationRequest;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import dev.webEng.project1.Services.ReservationService;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.Services.ResourceSearchService;
import dev.webEng.project1.Services.SystemSettingsService;
import dev.webEng.project1.Services.UserService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.security.CurrentUser;
import lombok.RequiredArgsConstructor;

/** Browsing resources, reserving them, "my reservations" and the profile. */
@Controller
@RequiredArgsConstructor
public class ReservationController {

    private final ResourceSearchService searchService;
    private final ResourceImageService imageService;
    private final ReservationService reservationService;
    private final FacultyAndDepartmentService facultyService;
    private final SystemSettingsService settingsService;
    private final UserService userService;
    private final FormHelper forms;

    // ==================== BROWSE ====================

    @GetMapping("/resources")
    public String browse(@CurrentUser User user,
            @ModelAttribute("criteria") ResourceSearchCriteria criteria, BindingResult errors, Model model) {
        List<Resource> resources = List.of();
        if (errors.hasErrors()) {
            model.addAttribute("error", "Some filters are not valid.");
        } else {
            try {
                resources = searchService.search(criteria, user.getRole()); // the service 
            } catch (ResponseStatusException refused) {
                model.addAttribute("error", refused.getReason());
            }
        }
        model.addAttribute("resources", resources);
        model.addAttribute("faculties", facultyService.getFaculties());
        model.addAttribute("departments", facultyService.getDepartments());
        model.addAttribute("resourceTypes", ResourceType.values());
        // only administrators can see inactive resources
        model.addAttribute("resourceStatuses", Arrays.stream(ResourceStatus.values())
                .filter(s -> s != ResourceStatus.INACTIVE || user.getRole().isAdmin()).toList());
        return "browse";
    }

    @GetMapping("/resources/{resourceId}")
    public String details(@CurrentUser User user, @PathVariable Long resourceId, Model model) {
        model.addAttribute("resource", searchService.findVisible(resourceId, user.getRole()));
        model.addAttribute("busyPeriods", reservationService.getUpcomingBusyPeriods(resourceId));
        model.addAttribute("maxHours", settingsService.getSettings().getMaxReservationHours());
        model.addAttribute("today", LocalDate.now());
        return "resource";
    }

    @GetMapping("/resources/{resourceId}/image")
    public ResponseEntity<byte[]> image(@CurrentUser User user, @PathVariable Long resourceId) {
        searchService.findVisible(resourceId, user.getRole()); // 404 when the user may not see it
        ResourceImageService.StoredImage image = imageService.find(resourceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.bytes());
    }

    // ==================== RESERVATIONS ====================

    @GetMapping("/reservations")
    public String myReservations(@CurrentUser User user, Model model) {
        LocalDateTime now = LocalDateTime.now();
        List<Reservation> all = reservationService.getMyReservations(user);
        // still open and not over yet; the rest is history
        List<Reservation> upcoming = all.stream()
                .filter(r -> ReservationStatus.OPEN.contains(r.getStatus()) && r.getEndTime().isAfter(now))
                .toList();
        model.addAttribute("upcoming", upcoming);
        model.addAttribute("past", all.stream().filter(r -> !upcoming.contains(r)).toList());
        model.addAttribute("now", now);
        return "my-reservations";
    }

    @PostMapping("/reservations")
    public String reserve(@CurrentUser User user, @RequestParam Long resourceId, @RequestParam LocalDate date,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            @RequestParam String purpose,
            RedirectAttributes redirect) {
        boolean sent = forms.submit(redirect, "Your request was sent. It is now waiting for approval.",
                () -> reservationService.createReservation(user, forms.validate(new ReservationRequest(
                        resourceId, date.atTime(startTime), date.atTime(endTime), purpose))));
        return sent ? "redirect:/reservations" : "redirect:/resources/" + resourceId;
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    public String cancel(@CurrentUser User user, @PathVariable Long reservationId, RedirectAttributes redirect) {
        forms.submit(redirect, "Reservation cancelled.",
                () -> reservationService.cancelMyReservation(user, reservationId));
        return "redirect:/reservations";
    }

    // ==================== PROFILE ====================

    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@CurrentUser User user,
            @ModelAttribute ProfileUpdateRequest form, RedirectAttributes redirect) {
        forms.submit(redirect, "Profile updated.",
                () -> userService.updateProfile(user.getId(), forms.validate(form)));
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@CurrentUser User user,
            @ModelAttribute PasswordChangeRequest form, RedirectAttributes redirect) {
        forms.submit(redirect, "Password changed.",
                () -> userService.changePassword(user.getId(), forms.validate(form)));
        return "redirect:/profile";
    }
}
