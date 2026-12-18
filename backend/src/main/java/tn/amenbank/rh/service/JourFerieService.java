package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.exception.BusinessException;
import tn.amenbank.rh.exception.NotFoundException;
import tn.amenbank.rh.model.JourFerie;
import tn.amenbank.rh.repository.JourFerieRepository;
import java.util.List;

@Service
@Transactional
public class JourFerieService {
    private final JourFerieRepository repo;

    public JourFerieService(JourFerieRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<JourFerieDto> lister(int annee) {
        return repo.findByDateBetweenOrderByDateAsc(java.time.LocalDate.of(annee, 1, 1), java.time.LocalDate.of(annee, 12, 31))
                .stream().map(j -> new JourFerieDto(j.getId(), j.getDate(), j.getLibelle())).toList();
    }

    public JourFerieDto ajouter(JourFerieRequest r) {
        if (repo.existsByDate(r.date())) throw new BusinessException("Ce jour férié existe déjà");
        JourFerie j = repo.save(JourFerie.builder().date(r.date()).libelle(r.libelle()).build());
        return new JourFerieDto(j.getId(), j.getDate(), j.getLibelle());
    }

    public void supprimer(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Jour férié introuvable");
        repo.deleteById(id);
    }
}
