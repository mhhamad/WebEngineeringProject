package dev.webEng.project1.config;

import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import dev.webEng.project1.Models.ComputerWorkstation;
import dev.webEng.project1.Models.Department;
import dev.webEng.project1.Models.Faculty;
import dev.webEng.project1.Models.Laboratory;
import dev.webEng.project1.Models.MaintenanceSchedule;
import dev.webEng.project1.Models.MeetingRoom;
import dev.webEng.project1.Models.Reservation;
import dev.webEng.project1.Models.Resource;
import dev.webEng.project1.Models.ScientificEquipment;
import dev.webEng.project1.Models.User;
import dev.webEng.project1.Models.enums.ReservationStatus;
import dev.webEng.project1.Models.enums.Role;
import dev.webEng.project1.Models.enums.ResourceStatus;
import dev.webEng.project1.Models.enums.ResourceType;
import dev.webEng.project1.Repositories.DepartmentRepository;
import dev.webEng.project1.Repositories.FacultyRepository;
import dev.webEng.project1.Repositories.MaintenanceScheduleRepository;
import dev.webEng.project1.Repositories.ReservationRepository;
import dev.webEng.project1.Repositories.UserRepository;
import dev.webEng.project1.Repositories.ResourceRepository;

/**
 * Inserts sample data so the search can be tried.
 * Runs ONLY with the "local" profile (never against the shared database).
 */
@Component
@Profile("local")
public class DevDataSeeder implements CommandLineRunner {

    private final FacultyRepository facultyRepo;
    private final DepartmentRepository departmentRepo;
    private final ResourceRepository resourceRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepo;
    private final ReservationRepository reservationRepo;
    private final MaintenanceScheduleRepository maintenanceRepo;

    public DevDataSeeder(FacultyRepository facultyRepo,
                         DepartmentRepository departmentRepo,
                         ResourceRepository resourceRepo,
                         PasswordEncoder passwordEncoder,
                         UserRepository userRepo,
                         ReservationRepository reservationRepo,
                         MaintenanceScheduleRepository maintenanceRepo) {
        this.passwordEncoder = passwordEncoder;
        this.userRepo = userRepo;
        this.reservationRepo = reservationRepo;
        this.maintenanceRepo = maintenanceRepo;
        this.facultyRepo = facultyRepo;
        this.departmentRepo = departmentRepo;
        this.resourceRepo = resourceRepo;
    }

    @Override
    public void run(String... args) {
        Faculty it = faculty("Information Technology");
        Faculty sci = faculty("Science");

        Department cs = department("Computer Science", it);
        Department se = department("Software Engineering", it);
        Department phys = department("Physics", sci);

        // --- Laboratories ---
        Laboratory lab1 = new Laboratory();
        fill(lab1, "Networks Lab", ResourceType.LABORATORY, "Building A, Floor 1", 30, ResourceStatus.AVAILABLE, true, cs);
        lab1.setLabNumber("A-101");
        lab1.setSupervisor("Dr. Samer");
        lab1.setAvailableWorkstations(30);
        lab1.setSupportedActivities("Networking, Cisco labs");
        resourceRepo.save(lab1);

        Laboratory lab2 = new Laboratory();
        fill(lab2, "Physics Lab", ResourceType.LABORATORY, "Building B, Floor 2", 20, ResourceStatus.UNDER_MAINTENANCE, true, phys);
        lab2.setLabNumber("B-201");
        lab2.setSupervisor("Dr. Lina");
        lab2.setAvailableWorkstations(0);
        lab2.setSupportedActivities("Optics, mechanics");
        resourceRepo.save(lab2);

        // --- Workstations ---
        ComputerWorkstation ws1 = new ComputerWorkstation();
        fill(ws1, "Dev Workstation 1", ResourceType.WORKSTATION, "Building A, Floor 1", 1, ResourceStatus.AVAILABLE, true, se);
        ws1.setSpecifications("Intel i7, 32GB RAM, RTX 3060");
        ws1.setInstalledSoftware("IntelliJ, Docker, PostgreSQL");
        ws1.setOperatingSystem("Windows 11");
        resourceRepo.save(ws1);

        ComputerWorkstation ws2 = new ComputerWorkstation();
        fill(ws2, "Faculty Workstation", ResourceType.WORKSTATION, "Building A, Floor 3", 1, ResourceStatus.AVAILABLE, false, cs);
        ws2.setSpecifications("Intel i9, 64GB RAM");
        ws2.setInstalledSoftware("MATLAB, Python");
        ws2.setOperatingSystem("Ubuntu 22.04");
        resourceRepo.save(ws2);

        // --- Equipment ---
        ScientificEquipment eq1 = new ScientificEquipment();
        fill(eq1, "Oscilloscope", ResourceType.EQUIPMENT, "Building B, Floor 2", 1, ResourceStatus.AVAILABLE, true, phys);
        eq1.setModel("Tektronix TBS1052");
        eq1.setSerialNumber("SN-1001");
        eq1.setUsageInstructions("Calibrate before use");
        eq1.setRequiredTraining("Basic electronics");
        resourceRepo.save(eq1);

        ScientificEquipment eq2 = new ScientificEquipment();
        fill(eq2, "Old Spectrometer", ResourceType.EQUIPMENT, "Building B, Floor 1", 1, ResourceStatus.INACTIVE, true, phys);
        eq2.setModel("SP-200");
        eq2.setSerialNumber("SN-1002");
        resourceRepo.save(eq2);

        // --- Meeting rooms (capacity = seatingCapacity, see note for the factory) ---
        MeetingRoom room1 = new MeetingRoom();
        fill(room1, "Meeting Room Alpha", ResourceType.MEETING_ROOM, "Building C, Floor 1", 12, ResourceStatus.AVAILABLE, true, cs);
        room1.setRoomNumber("C-10");
        room1.setSeatingCapacity(12);
        room1.setFacilities("Projector, whiteboard");
        resourceRepo.save(room1);

        MeetingRoom room2 = new MeetingRoom();
        fill(room2, "Board Room", ResourceType.MEETING_ROOM, "Building C, Floor 3", 25, ResourceStatus.UNAVAILABLE, false, se);
        room2.setRoomNumber("C-30");
        room2.setSeatingCapacity(25);
        room2.setFacilities("Video conference");
        resourceRepo.save(room2);

        // --- A user, one reservation and one maintenance period (for the date/time search) ---
        User student = user("Test Student", "student@test.local", 9003L, Role.STUDENT, cs);
        user("Test Faculty Member", "faculty@test.local", 9004L, Role.FACULTY_MEMBER, cs);
        user("Test Lab Admin", "labadmin@test.local", 9002L, Role.LAB_ADMIN, cs);
        user("Test System Admin", "admin@test.local", 9001L, Role.SYSTEM_ADMIN, cs);

        // Networks Lab is booked on 2026-12-25 from 10:00 to 12:00
        Reservation booked = new Reservation();
        booked.setUser(student);
        booked.setResource(lab1);
        booked.setStartTime(LocalDateTime.of(2026, 12, 25, 10, 0));
        booked.setEndTime(LocalDateTime.of(2026, 12, 25, 12, 0));
        booked.setPurpose("Test booking");
        booked.setStatus(ReservationStatus.APPROVED);
        reservationRepo.save(booked);

        // Oscilloscope is under maintenance on 2026-12-25 from 13:00 to 15:00
        MaintenanceSchedule maint = new MaintenanceSchedule();
        maint.setResource(eq1);
        maint.setStartTime(LocalDateTime.of(2026, 12, 25, 13, 0));
        maint.setEndTime(LocalDateTime.of(2026, 12, 25, 15, 0));
        maint.setReason("Calibration");
        maintenanceRepo.save(maint);

        System.out.println(">>> Seeded " + resourceRepo.count() + " resources");
        System.out.println(">>> Dev users (password Passw0rd!): student@test.local, faculty@test.local, labadmin@test.local, admin@test.local");
    }

    /** Dev-only login user. Password for all of them: Passw0rd! */
    private User user(String fullName, String email, Long universityId, Role role, Department department) {
        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email);
        u.setUniversityId(universityId);
        u.setPasswordHash(passwordEncoder.encode("Passw0rd!"));
        u.setRole(role);
        u.setDepartment(department);
        return userRepo.save(u);
    }

    private Faculty faculty(String name) {
        Faculty f = new Faculty();
        f.setName(name);
        return facultyRepo.save(f);
    }

    private Department department(String name, Faculty faculty) {
        Department d = new Department();
        d.setName(name);
        d.setFaculty(faculty);
        return departmentRepo.save(d);
    }

    private void fill(Resource r, String name, ResourceType type, String location, int capacity,
                      ResourceStatus status, boolean studentAccessible, Department dept) {
        r.setName(name);
        r.setType(type);
        r.setLocation(location);
        r.setCapacity(capacity);
        r.setStatus(status);
        r.setStudentAccessible(studentAccessible);
        r.setOpenTime(LocalTime.of(8, 0));
        r.setCloseTime(LocalTime.of(17, 0));
        r.setDepartment(dept);
    }
}
