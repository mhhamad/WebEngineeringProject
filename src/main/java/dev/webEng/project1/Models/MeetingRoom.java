package dev.webEng.project1.Models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@PrimaryKeyJoinColumn(name = "resource_id")
@Table(name = "meeting_rooms")
public class MeetingRoom extends Resource {

    @Column(nullable = false, unique = true)
    private String roomNumber;

    private Integer seatingCapacity;

    @Column(columnDefinition = "TEXT")
    private String facilities;
}
