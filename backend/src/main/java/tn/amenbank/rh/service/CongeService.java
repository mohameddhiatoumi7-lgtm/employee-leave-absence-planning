package tn.amenbank.rh.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.exception.BusinessException;
import tn.amenbank.rh.exception.NotFoundException;
import tn.amenbank.rh.model.*;
import tn.amenbank.rh.repository.DemandeCongeRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
@Transactional
public class CongeService {
    private final DemandeCongeRepository repo;
    private final JoursOuvresService jours;
    private final AuthService auth;

    public CongeService(DemandeCongeRepository repo, JoursOuvresService jours, AuthService auth) {
        this.repo = repo; this.jours = jours; this.auth = auth;
    }

    public CongeDto demander(CongeRequest r) {
        Employe e = auth.current();
        if (r.dateFin().isBefore(r.dateDebut())) throw new BusinessException("La date de fin précède la date de début");
        if (r.dateDebut().isBefore(LocalDate.now()) && r.type() == TypeConge.ANNUEL)
            throw new BusinessException("Un congé annuel ne peut pas être demandé dans le passé");
        double nb = jours.compter(r.dateDebut(), r.dateFin());
        if (nb <= 0) throw new BusinessException("La période choisie ne contient aucun jour ouvré");
        if (!repo.chevauchements(e.getId(), r.dateDebut(), r.dateFin(),
                EnumSet.of(StatutConge.EN_ATTENTE, StatutConge.APPROUVEE)).isEmpty())
            throw new BusinessException("Une demande existe déjà sur cette période");
        if (r.type().isDeduitDuSolde() && nb > e.getSoldeConges())
            throw new BusinessException("Solde insuffisant : " + e.getSoldeConges() + " jour(s) restant(s), " + nb + " demandé(s)");
        DemandeConge d = DemandeConge.builder().employe(e).type(r.type()).dateDebut(r.dateDebut())
                .dateFin(r.dateFin()).nbJours(nb).motif(r.motif()).build();
        return CongeDto.of(repo.save(d));
    }

    @Transactional(readOnly = true)
    public List<CongeDto> mesDemandes() {
        return repo.findByEmployeIdOrderByDateDemandeDesc(auth.current().getId()).stream().map(CongeDto::of).toList();
    }

    /** Demandes à traiter : l'équipe pour un manager, tout le monde pour RH/ADMIN. */
    @Transactional(readOnly = true)
    public List<CongeDto> demandesVisibles() {
        Employe u = auth.current();
        var l = (u.getRole() == Role.RH || u.getRole() == Role.ADMIN)
                ? repo.findAllByOrderByDateDemandeDesc()
                : repo.findByEmployeManagerIdOrderByDateDemandeDesc(u.getId());
        return l.stream().map(CongeDto::of).toList();
    }

    /** Calendrier d'équipe : congés approuvés sur la période. */
    @Transactional(readOnly = true)
    public List<CongeDto> calendrier(LocalDate debut, LocalDate fin) {
        return repo.parPeriode(StatutConge.APPROUVEE, debut, fin).stream().map(CongeDto::of).toList();
    }

    public CongeDto approuver(Long id, DecisionRequest r) {
        Employe v = auth.current();
        DemandeConge d = chargerPourDecision(id, v);
        Employe e = d.getEmploye();
        if (d.getType().isDeduitDuSolde()) {
            if (d.getNbJours() > e.getSoldeConges()) throw new BusinessException("Solde insuffisant pour approuver cette demande");
            e.setSoldeConges(e.getSoldeConges() - d.getNbJours());
        }
        return decider(d, StatutConge.APPROUVEE, v, r);
    }

    public CongeDto refuser(Long id, DecisionRequest r) {
        Employe v = auth.current();
        return decider(chargerPourDecision(id, v), StatutConge.REFUSEE, v, r);
    }

    public CongeDto annuler(Long id) {
        Employe u = auth.current();
        DemandeConge d = repo.findById(id).orElseThrow(() -> new NotFoundException("Demande introuvable"));
        boolean rh = u.getRole() == Role.RH || u.getRole() == Role.ADMIN;
        if (!d.getEmploye().getId().equals(u.getId()) && !rh) throw new BusinessException("Vous ne pouvez annuler que vos propres demandes");
        if (d.getStatut() == StatutConge.REFUSEE || d.getStatut() == StatutConge.ANNULEE)
            throw new BusinessException("Cette demande est déjà clôturée");
        if (d.getStatut() == StatutConge.APPROUVEE) {
            if (!d.getDateDebut().isAfter(LocalDate.now())) throw new BusinessException("Un congé déjà commencé ne peut plus être annulé");
            if (d.getType().isDeduitDuSolde()) {
                Employe e = d.getEmploye();
                e.setSoldeConges(e.getSoldeConges() + d.getNbJours());
            }
        }
        d.setStatut(StatutConge.ANNULEE);
        return CongeDto.of(d);
    }

    private DemandeConge chargerPourDecision(Long id, Employe validateur) {
        DemandeConge d = repo.findById(id).orElseThrow(() -> new NotFoundException("Demande introuvable"));
        if (d.getStatut() != StatutConge.EN_ATTENTE) throw new BusinessException("Cette demande a déjà été traitée");
        if (d.getEmploye().getId().equals(validateur.getId()) && validateur.getRole() != Role.ADMIN)
            throw new BusinessException("Vous ne pouvez pas valider votre propre demande");
        boolean rh = validateur.getRole() == Role.RH || validateur.getRole() == Role.ADMIN;
        Employe mgr = d.getEmploye().getManager();
        if (!rh && (mgr == null || !mgr.getId().equals(validateur.getId())))
            throw new BusinessException("Cette demande n'appartient pas à votre équipe");
        return d;
    }

    private CongeDto decider(DemandeConge d, StatutConge s, Employe v, DecisionRequest r) {
        d.setStatut(s);
        d.setValidateur(v);
        d.setCommentaireValidateur(r == null ? null : r.commentaire());
        d.setDateDecision(LocalDateTime.now());
        return CongeDto.of(d);
    }
}
