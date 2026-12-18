package tn.amenbank.rh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.amenbank.rh.model.DemandeConge;
import tn.amenbank.rh.model.StatutConge;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface DemandeCongeRepository extends JpaRepository<DemandeConge, Long> {
    List<DemandeConge> findByEmployeIdOrderByDateDemandeDesc(Long employeId);
    List<DemandeConge> findByEmployeManagerIdOrderByDateDemandeDesc(Long managerId);
    List<DemandeConge> findAllByOrderByDateDemandeDesc();
    long countByStatut(StatutConge statut);

    /** Demandes (hors refusées/annulées) qui chevauchent la période pour un employé. */
    @Query("select d from DemandeConge d where d.employe.id = :emp and d.statut in :statuts "
         + "and d.dateDebut <= :fin and d.dateFin >= :debut")
    List<DemandeConge> chevauchements(@Param("emp") Long emp, @Param("debut") LocalDate debut,
                                      @Param("fin") LocalDate fin, @Param("statuts") Collection<StatutConge> statuts);

    @Query("select d from DemandeConge d where d.statut = :statut and d.dateDebut <= :fin and d.dateFin >= :debut")
    List<DemandeConge> parPeriode(@Param("statut") StatutConge statut, @Param("debut") LocalDate debut,
                                  @Param("fin") LocalDate fin);
}
