package dev.webEng.project1.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.webEng.project1.Models.ApprovalHistory;

import java.util.List;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    List<ApprovalHistory> findByReservationIdOrderByActedAtAsc(Long reservationId);
}
