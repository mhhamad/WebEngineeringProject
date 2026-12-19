package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@PrimaryKeyJoinColumn(name = "resource_id")
@Table(name = "equipment")
public class ScientificEquipment extends Resource {

    private String model;

    @Column(nullable = false, unique = true)
    private String serialNumber;

    @Column(columnDefinition = "TEXT")
    private String usageInstructions;

    private String requiredTraining;
}
