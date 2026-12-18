package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.amenbank.rh.model.Employe;
import java.util.List;
import java.util.Optional;

public interface EmployeRepository extends JpaRepository<Employe, Long> {
    Optional<Employe> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByMatricule(String matricule);
    List<Employe> findByManagerId(Long managerId);
}
