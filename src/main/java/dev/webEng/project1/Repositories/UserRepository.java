package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUniversityId(String universityId);
}
