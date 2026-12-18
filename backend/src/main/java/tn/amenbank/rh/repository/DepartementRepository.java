package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.amenbank.rh.model.Departement;
import java.util.Optional;

public interface DepartementRepository extends JpaRepository<Departement, Long> {
    Optional<Departement> findByNom(String nom);
}
