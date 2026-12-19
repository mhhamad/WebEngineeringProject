package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@PrimaryKeyJoinColumn(name = "resource_id")
@Table(name = "laboratories")
public class Laboratory extends Resource {

    @Column(nullable = false, unique = true)
    private String labNumber;

    private String supervisor;

    private Integer availableWorkstations;

    @Column(columnDefinition = "TEXT")
    private String supportedActivities;
}
