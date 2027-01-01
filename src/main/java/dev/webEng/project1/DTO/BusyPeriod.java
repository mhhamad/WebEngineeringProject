package dev.webEng.project1.DTO;

import java.time.LocalDateTime;

/** A time when a resource cannot be reserved. It never says who reserved it. */
public record BusyPeriod(String kind, LocalDateTime startTime, LocalDateTime endTime) {
}
