package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** System-wide settings. The table has a single row (id 1); without it the defaults below apply. */
@Entity
@Getter
@Setter
@Table(name = "system_settings")
public class SystemSettings {

    public static final Long ONLY_ID = 1L;

    @Id
    private Long id = ONLY_ID;

    /** false = nobody can sign up */
    @Column(nullable = false)
    private boolean registrationOpen = true;

    /** For example just.edu.jo (subdomains included). null = any email */
    private String allowedEmailDomain;

    /** Longest reservation that can be requested */
    @Column(nullable = false)
    private int maxReservationHours = 24;
}
