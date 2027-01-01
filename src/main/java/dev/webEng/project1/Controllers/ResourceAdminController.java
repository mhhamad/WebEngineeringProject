package dev.webEng.project1.Controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ResourceCategoryService;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.security.CurrentUser;
import lombok.RequiredArgsConstructor;

/** Managing resources, their images and their maintenance (both administrator roles). */
@Controller
@RequestMapping("/admin/resources")
@RequiredArgsConstructor
public class ResourceAdminController {

    private final ResourceAdminService resourceService;
    private final ResourceImageService imageService;
    private final ReservationAdminService reservationService;
    private final FacultyAndDepartmentService facultyService;
    private final ResourceCategoryService categoryService;
    private final FormHelper forms;

    @GetMapping
    public String resources(@CurrentUser User user, Model model) {
        model.addAttribute("resources", resourceService.getResources(user));
        // a lab administrator can only use their own department
        model.addAttribute("departments", user.getRole() == Role.LAB_ADMIN
                ? List.of(user.getDepartment()) : facultyService.getDepartments());
        model.addAttribute("categories", categoryService.getCategories());
        model.addAttribute("resourceTypes", ResourceType.values());
        model.addAttribute("resourceStatuses", ResourceStatus.values());
        return "resources";
    }

    /** Utilization, reservation history and maintenance of one resource. */
    @GetMapping("/{resourceId}")
    public String usage(@CurrentUser User user, @PathVariable Long resourceId, Model model) {
        List<Reservation> reservations = reservationService.getReservations(user, resourceId);
        model.addAttribute("resource", resourceService.getResource(user, resourceId));
        model.addAttribute("reservations", reservations);
        model.addAttribute("statistics", reservationService.countByStatus(reservations));
        model.addAttribute("reservedHours", reservationService.reservedHours(reservations));
        model.addAttribute("maintenance", reservationService.getMaintenance(user, resourceId));
        return "resource-usage";
    }

    @PostMapping
    public String create(@CurrentUser User user, @ModelAttribute ResourceRequest form,
            @RequestParam(required = false) MultipartFile image,
            RedirectAttributes redirect) {
        forms.submit(redirect, "Resource created.", () -> {
            Resource resource = resourceService.createResource(user, forms.validate(form));
            if (image != null && !image.isEmpty()) {
                try {
                    imageService.upload(user, resource.getId(), image);
                } catch (ResponseStatusException refused) { // the resource stays saved; both messages are shown
                    redirect.addFlashAttribute("error", refused.getReason());
                }
            }
        });
        return "redirect:/admin/resources";
    }

    @PostMapping("/{resourceId}/update")
    public String update(@CurrentUser User user,
            @PathVariable Long resourceId, @ModelAttribute ResourceRequest form, RedirectAttributes redirect) {
        forms.submit(redirect, "Resource updated.",
                () -> resourceService.updateResource(user, resourceId, forms.validate(form)));
        return "redirect:/admin/resources";
    }

    @PostMapping("/{resourceId}/status")
    public String changeStatus(@CurrentUser User user,
            @PathVariable Long resourceId, @RequestParam ResourceStatus status, RedirectAttributes redirect) {
        forms.submit(redirect, "Resource status changed.",
                () -> resourceService.changeStatus(user, resourceId, status));
        return "redirect:/admin/resources";
    }

    @PostMapping("/{resourceId}/image")
    public String uploadImage(@CurrentUser User user,
            @PathVariable Long resourceId, @RequestParam("file") MultipartFile file, RedirectAttributes redirect) {
        forms.submit(redirect, "Resource image uploaded.", () -> imageService.upload(user, resourceId, file));
        return "redirect:/admin/resources";
    }

    @PostMapping("/{resourceId}/delete")
    public String delete(@CurrentUser User user, @PathVariable Long resourceId, RedirectAttributes redirect) {
        forms.submit(redirect, () -> {
            if (resourceService.deleteResource(user, resourceId)) {
                imageService.deleteStoredImage(resourceId);
                return "Resource deleted.";
            }
            return "The resource has reservations or maintenance, so it was set to inactive and its history is kept.";
        });
        return "redirect:/admin/resources";
    }

    @PostMapping("/{resourceId}/maintenance")
    public String scheduleMaintenance(@CurrentUser User user,
            @PathVariable Long resourceId, @ModelAttribute MaintenanceRequest form, RedirectAttributes redirect) {
        forms.submit(redirect, "Maintenance scheduled.",
                () -> reservationService.scheduleMaintenance(user, resourceId, forms.validate(form)));
        return "redirect:/admin/resources/" + resourceId;
    }
}
