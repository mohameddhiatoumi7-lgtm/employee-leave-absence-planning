package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.amenbank.rh.model.Absence;
import java.time.LocalDate;
import java.util.List;

public interface AbsenceRepository extends JpaRepository<Absence, Long> {
    List<Absence> findByEmployeIdOrderByDateDesc(Long employeId);
    List<Absence> findByEmployeManagerIdOrderByDateDesc(Long managerId);
    List<Absence> findAllByOrderByDateDesc();
    long countByDateBetween(LocalDate from, LocalDate to);
}
