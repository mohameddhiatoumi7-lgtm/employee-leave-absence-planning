package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.amenbank.rh.model.JourFerie;
import java.time.LocalDate;
import java.util.List;

public interface JourFerieRepository extends JpaRepository<JourFerie, Long> {
    List<JourFerie> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);
    boolean existsByDate(LocalDate date);
}
