package dev.webEng.project1.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.webEng.project1.DTO.DepartmentRequest;
import dev.webEng.project1.DTO.MaintenanceRequest;
import dev.webEng.project1.DTO.ResourceRequest;
import dev.webEng.project1.DTO.ResourcePageForm;
import dev.webEng.project1.DTO.ResourceStatusRequest;
import dev.webEng.project1.DTO.ResourceUpdateRequest;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ResourceAdminService;
import dev.webEng.project1.Services.ResourceImageService;
import dev.webEng.project1.Strategy.ResourceSearchCriteria;
import dev.webEng.project1.security.WebUserDetails;

import java.time.LocalDateTime;

@Controller
public class PagesController {

    private final FacultyAndDepartmentService facultyService;
    private final ResourceAdminService resourceAdminService;
    private final ResourceImageService resourceImageService;
    private final ReservationAdminService reservationAdminService;

    public PagesController(FacultyAndDepartmentService facultyService,
            ResourceAdminService resourceAdminService,
            ResourceImageService resourceImageService,
            ReservationAdminService reservationAdminService) {
        this.facultyService = facultyService;
        this.resourceAdminService = resourceAdminService;
        this.resourceImageService = resourceImageService;
        this.reservationAdminService = reservationAdminService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @GetMapping("/home")
    public String home(@AuthenticationPrincipal WebUserDetails principal, Model model) {
        User user = principal.getUser();
        Role role = user.getRole();

        model.addAttribute("user", user);
        model.addAttribute("role", role);
        model.addAttribute("isStudent", role == Role.STUDENT);
        model.addAttribute("isFacultyMember", role == Role.FACULTY_MEMBER);
        model.addAttribute("isLabAdmin", role == Role.LAB_ADMIN);
        model.addAttribute("isSystemAdmin", role == Role.SYSTEM_ADMIN);
        return "home";
    }

    @GetMapping("/admin/resources")
    public String resources(@AuthenticationPrincipal WebUserDetails principal,
            Model model) {
        model.addAttribute("resources", resourceAdminService.getResources(
                principal.getUser(), new ResourceSearchCriteria()));
        model.addAttribute("departments", facultyService.getDepartments());
        model.addAttribute("resourceTypes", ResourceType.values());
        model.addAttribute("resourceStatuses", ResourceStatus.values());
        return "resources";
    }

    @PostMapping("/admin/resources")
    public String createResource(@AuthenticationPrincipal WebUserDetails principal,
            @ModelAttribute ResourcePageForm form,
            RedirectAttributes redirectAttributes) {
        try {
            ResourceRequest request = ResourceRequest.from(form);
            dev.webEng.project1.Models.Resource resource = resourceAdminService.createResource(principal.getUser(),
                    request);
            MultipartFile image = form.getImage();
            if (image != null && !image.isEmpty()) {
                resourceImageService.upload(principal.getUser(), resource.getId(), image);
            }
            redirectAttributes.addFlashAttribute(
                    "success",
                    image != null && !image.isEmpty()
                            ? "Resource and image created."
                            : "Resource created.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @PostMapping("/admin/resources/{resourceId}/update")
    public String updateResource(@AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @ModelAttribute ResourcePageForm form,
            RedirectAttributes redirectAttributes) {
        try {
            ResourceUpdateRequest request = ResourceUpdateRequest.from(form);
            resourceAdminService.updateResource(principal.getUser(), resourceId, request);
            redirectAttributes.addFlashAttribute("success", "Resource updated.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @PostMapping("/admin/resources/{resourceId}/status")
    public String changeResourceStatus(@AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @RequestParam ResourceStatus status,
            RedirectAttributes redirectAttributes) {
        try {
            resourceAdminService.changeStatus(principal.getUser(), resourceId, status);
            redirectAttributes.addFlashAttribute("success", "Resource status changed.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @PostMapping("/admin/resources/{resourceId}/image")
    public String uploadResourceImage(@AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        try {
            resourceImageService.upload(principal.getUser(), resourceId, file);
            redirectAttributes.addFlashAttribute("success", "Resource image uploaded.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @PostMapping("/admin/resources/{resourceId}/delete")
    public String deleteResource(@AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            RedirectAttributes redirectAttributes) {
        try {
            resourceAdminService.deleteResource(principal.getUser(), resourceId);
            redirectAttributes.addFlashAttribute("success", "Resource deleted or deactivated.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @PostMapping("/admin/resources/{resourceId}/maintenance")
    public String scheduleMaintenance(@AuthenticationPrincipal WebUserDetails principal,
            @PathVariable Long resourceId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime,
            @RequestParam String reason,
            RedirectAttributes redirectAttributes) {
        try {
            reservationAdminService.scheduleMaintenance(
                    principal.getUser(), resourceId, new MaintenanceRequest(startTime, endTime, reason));
            redirectAttributes.addFlashAttribute("success", "Maintenance scheduled.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/resources";
    }

    @GetMapping("/admin/reference/faculties")
    public String faculties(Model model) {
        model.addAttribute("faculties", facultyService.getFaculties());
        return "faculties";
    }

    @PostMapping("/admin/reference/faculties")
    public String createFaculty(@RequestParam String name,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.createFaculty(name);
            redirectAttributes.addFlashAttribute("success", "Faculty created.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/faculties";
    }

    @PostMapping("/admin/reference/faculties/{facultyId}/update")
    public String updateFaculty(@PathVariable Long facultyId,
            @RequestParam String name,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.updateFaculty(facultyId, name);
            redirectAttributes.addFlashAttribute("success", "Faculty updated.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/faculties";
    }

    @PostMapping("/admin/reference/faculties/{facultyId}/delete")
    public String deleteFaculty(@PathVariable Long facultyId,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.deleteFaculty(facultyId);
            redirectAttributes.addFlashAttribute("success", "Faculty deleted.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/faculties";
    }

    @GetMapping("/admin/reference/departments")
    public String departments(Model model) {
        model.addAttribute("departments", facultyService.getDepartments());
        model.addAttribute("faculties", facultyService.getFaculties());
        return "departments";
    }

    @PostMapping("/admin/reference/departments")
    public String createDepartment(@RequestParam String name,
            @RequestParam Long facultyId,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.createDepartment(new DepartmentRequest(name, facultyId));
            redirectAttributes.addFlashAttribute("success", "Department created.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/departments";
    }

    @PostMapping("/admin/reference/departments/{departmentId}/update")
    public String updateDepartment(@PathVariable Long departmentId,
            @RequestParam String name,
            @RequestParam Long facultyId,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.updateDepartment(departmentId, new DepartmentRequest(name, facultyId));
            redirectAttributes.addFlashAttribute("success", "Department updated.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/departments";
    }

    @PostMapping("/admin/reference/departments/{departmentId}/delete")
    public String deleteDepartment(@PathVariable Long departmentId,
            RedirectAttributes redirectAttributes) {
        try {
            facultyService.deleteDepartment(departmentId);
            redirectAttributes.addFlashAttribute("success", "Department deleted.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/reference/departments";
    }
}
