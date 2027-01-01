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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dev.webEng.project1.DTO.SystemSettingsRequest;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Services.FacultyAndDepartmentService;
import dev.webEng.project1.Services.ReservationAdminService;
import dev.webEng.project1.Services.ResourceCategoryService;
import dev.webEng.project1.Services.SystemSettingsService;
import dev.webEng.project1.Services.UserService;
import dev.webEng.project1.security.CurrentUser;
import lombok.RequiredArgsConstructor;

/**
 * Reservation decisions (both administrator roles), and users, faculties, departments, categories
 * and settings (system administrator only, see SecurityConfig).
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ReservationAdminService reservationService;
    private final UserService userService;
    private final FacultyAndDepartmentService facultyService;
    private final ResourceCategoryService categoryService;
    private final SystemSettingsService settingsService;
    private final FormHelper forms;

    // ==================== RESERVATIONS ====================

    @GetMapping("/reservations")
    public String reservations(@CurrentUser User user,
            @RequestParam(required = false) ReservationStatus status, Model model) {
        List<Reservation> all = reservationService.getReservations(user);
        model.addAttribute("total", all.size());
        model.addAttribute("statistics", reservationService.countByStatus(all));
        model.addAttribute("reservations",
                all.stream().filter(r -> status == null || r.getStatus() == status).toList());
        model.addAttribute("selectedStatus", status);
        return "admin-reservations";
    }

    @GetMapping("/reservations/{reservationId}")
    public String reservation(@CurrentUser User user, @PathVariable Long reservationId, Model model) {
        model.addAttribute("reservation", reservationService.getReservation(user, reservationId));
        model.addAttribute("history", reservationService.getHistory(user, reservationId));
        return "admin-reservation";
    }

    @PostMapping("/reservations/{reservationId}/approve")
    public String approve(@CurrentUser User user, @PathVariable Long reservationId, RedirectAttributes redirect) {
        forms.submit(redirect, "Reservation approved.", () -> reservationService.approve(user, reservationId));
        return "redirect:/admin/reservations/" + reservationId;
    }

    @PostMapping("/reservations/{reservationId}/reject")
    public String reject(@CurrentUser User user,
            @PathVariable Long reservationId, @RequestParam String reason, RedirectAttributes redirect) {
        forms.submit(redirect, "Reservation rejected.", () -> reservationService.reject(user, reservationId, reason));
        return "redirect:/admin/reservations/" + reservationId;
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    public String cancel(@CurrentUser User user, @PathVariable Long reservationId, RedirectAttributes redirect) {
        forms.submit(redirect, "Reservation cancelled.", () -> reservationService.cancel(user, reservationId));
        return "redirect:/admin/reservations/" + reservationId;
    }

    @PostMapping("/reservations/{reservationId}/complete")
    public String complete(@CurrentUser User user, @PathVariable Long reservationId, RedirectAttributes redirect) {
        forms.submit(redirect, "Reservation completed.", () -> reservationService.complete(user, reservationId));
        return "redirect:/admin/reservations/" + reservationId;
    }

    // ==================== USERS ====================

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getUsers());
        model.addAttribute("roles", Role.values());
        return "users";
    }

    @PostMapping("/users/{userId}/role")
    public String changeRole(@CurrentUser User user,
            @PathVariable Long userId, @RequestParam Role role, RedirectAttributes redirect) {
        forms.submit(redirect, "Role changed.", () -> userService.changeRole(user.getId(), userId, role));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{userId}/block")
    public String block(@CurrentUser User user, @PathVariable Long userId, RedirectAttributes redirect) {
        forms.submit(redirect, "User blocked.", () -> userService.setBlocked(user.getId(), userId, true));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{userId}/unblock")
    public String unblock(@CurrentUser User user, @PathVariable Long userId, RedirectAttributes redirect) {
        forms.submit(redirect, "User unblocked.", () -> userService.setBlocked(user.getId(), userId, false));
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{userId}/delete")
    public String deleteUser(@CurrentUser User user, @PathVariable Long userId, RedirectAttributes redirect) {
        forms.submit(redirect, "User deleted.", () -> userService.deleteUser(user.getId(), userId));
        return "redirect:/admin/users";
    }

    // ==================== FACULTIES ====================

    @GetMapping("/reference/faculties")
    public String faculties(Model model) {
        model.addAttribute("faculties", facultyService.getFaculties());
        return "faculties";
    }

    @PostMapping("/reference/faculties")
    public String createFaculty(@RequestParam String name, RedirectAttributes redirect) {
        forms.submit(redirect, "Faculty created.", () -> facultyService.createFaculty(name));
        return "redirect:/admin/reference/faculties";
    }

    @PostMapping("/reference/faculties/{facultyId}/update")
    public String updateFaculty(@PathVariable Long facultyId, @RequestParam String name,
            RedirectAttributes redirect) {
        forms.submit(redirect, "Faculty updated.", () -> facultyService.updateFaculty(facultyId, name));
        return "redirect:/admin/reference/faculties";
    }

    @PostMapping("/reference/faculties/{facultyId}/delete")
    public String deleteFaculty(@PathVariable Long facultyId, RedirectAttributes redirect) {
        forms.submit(redirect, "Faculty deleted.", () -> facultyService.deleteFaculty(facultyId));
        return "redirect:/admin/reference/faculties";
    }

    // ==================== DEPARTMENTS ====================

    @GetMapping("/reference/departments")
    public String departments(Model model) {
        model.addAttribute("faculties", facultyService.getFaculties());
        model.addAttribute("departments", facultyService.getDepartments());
        return "departments";
    }

    @PostMapping("/reference/departments")
    public String createDepartment(@RequestParam String name, @RequestParam Long facultyId,
            RedirectAttributes redirect) {
        forms.submit(redirect, "Department created.", () -> facultyService.createDepartment(name, facultyId));
        return "redirect:/admin/reference/departments";
    }

    @PostMapping("/reference/departments/{departmentId}/update")
    public String updateDepartment(@PathVariable Long departmentId, @RequestParam String name,
            @RequestParam Long facultyId, RedirectAttributes redirect) {
        forms.submit(redirect, "Department updated.",
                () -> facultyService.updateDepartment(departmentId, name, facultyId));
        return "redirect:/admin/reference/departments";
    }

    @PostMapping("/reference/departments/{departmentId}/delete")
    public String deleteDepartment(@PathVariable Long departmentId, RedirectAttributes redirect) {
        forms.submit(redirect, "Department deleted.", () -> facultyService.deleteDepartment(departmentId));
        return "redirect:/admin/reference/departments";
    }

    // ==================== CATEGORIES ====================

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.getCategories());
        return "categories";
    }

    @PostMapping("/categories")
    public String createCategory(@RequestParam String name, RedirectAttributes redirect) {
        forms.submit(redirect, "Category created.", () -> categoryService.createCategory(name));
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{categoryId}/update")
    public String updateCategory(@PathVariable Long categoryId, @RequestParam String name,
            RedirectAttributes redirect) {
        forms.submit(redirect, "Category updated.", () -> categoryService.updateCategory(categoryId, name));
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{categoryId}/delete")
    public String deleteCategory(@PathVariable Long categoryId, RedirectAttributes redirect) {
        forms.submit(redirect, "Category deleted.", () -> categoryService.deleteCategory(categoryId));
        return "redirect:/admin/categories";
    }

    // ==================== SETTINGS ====================

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("settings", settingsService.getSettings());
        return "settings";
    }

    @PostMapping("/settings")
    public String updateSettings(@ModelAttribute SystemSettingsRequest form, RedirectAttributes redirect) {
        forms.submit(redirect, "Settings saved.", () -> settingsService.updateSettings(forms.validate(form)));
        return "redirect:/admin/settings";
    }
}
