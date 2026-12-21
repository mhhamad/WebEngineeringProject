package dev.webEng.project1.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUniversityId(Long universityId);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByUniversityIdAndIdNot(Long universityId, Long id);
}
