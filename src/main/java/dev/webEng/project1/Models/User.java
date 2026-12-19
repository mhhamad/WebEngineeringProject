package dev.webEng.project1.Models;


import dev.webEng.project1.Models.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** One table for all four roles. The faculty is department.getFaculty(). */
@Entity
@Table(name = "users")
@Getter @Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String universityId;

    /** BCrypt hash, never the plain password. */
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private boolean blocked = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "department_id")
    private Department department;
}
