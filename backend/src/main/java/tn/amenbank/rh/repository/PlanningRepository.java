package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.amenbank.rh.model.PlanningEntry;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlanningRepository extends JpaRepository<PlanningEntry, Long> {
    List<PlanningEntry> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);
    List<PlanningEntry> findByEmployeIdAndDateBetweenOrderByDateAsc(Long employeId, LocalDate from, LocalDate to);
    List<PlanningEntry> findByEmployeManagerIdAndDateBetweenOrderByDateAsc(Long managerId, LocalDate from, LocalDate to);
    Optional<PlanningEntry> findByEmployeIdAndDate(Long employeId, LocalDate date);
}
