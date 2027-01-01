package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** An optional group of resources, managed by the system administrator (for example "Research"). */
@Entity
@Getter
@Setter
@Table(name = "resource_categories")
public class ResourceCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
}
