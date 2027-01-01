package dev.webEng.project1.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.User;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Also finds accounts that were saved with capital letters in the email. */
    Optional<User> findFirstByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByUniversityId(Long universityId);
}
