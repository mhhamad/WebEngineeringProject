package dev.webEng.project1.Models.enums;

public enum Role {
    STUDENT, FACULTY_MEMBER, LAB_ADMIN, SYSTEM_ADMIN;

    public boolean isAdmin() {
        return this == LAB_ADMIN || this == SYSTEM_ADMIN;
    }
}
