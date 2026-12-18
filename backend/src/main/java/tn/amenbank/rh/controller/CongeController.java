package tn.amenbank.rh.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.amenbank.rh.dto.Dtos.*;
import tn.amenbank.rh.service.CongeService;
import tn.amenbank.rh.service.JoursOuvresService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conges")
public class CongeController {
    private final CongeService service;
    private final JoursOuvresService jours;

    public CongeController(CongeService service, JoursOuvresService jours) { this.service = service; this.jours = jours; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CongeDto demander(@Valid @RequestBody CongeRequest r) { return service.demander(r); }

    @GetMapping("/mes-demandes")
    public List<CongeDto> mesDemandes() { return service.mesDemandes(); }

    @GetMapping("/a-traiter") @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public List<CongeDto> aTraiter() { return service.demandesVisibles(); }

    @GetMapping("/calendrier")
    public List<CongeDto> calendrier(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return service.calendrier(debut, fin);
    }

    /** Simulation du nombre de jours ouvrés avant de soumettre la demande. */
    @GetMapping("/jours-ouvres")
    public Map<String, Double> joursOuvres(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return Map.of("jours", fin.isBefore(debut) ? 0 : jours.compter(debut, fin));
    }

    @PutMapping("/{id}/approuver") @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public CongeDto approuver(@PathVariable Long id, @Valid @RequestBody(required = false) DecisionRequest r) { return service.approuver(id, r); }

    @PutMapping("/{id}/refuser") @PreAuthorize("hasAnyRole('MANAGER','RH','ADMIN')")
    public CongeDto refuser(@PathVariable Long id, @Valid @RequestBody(required = false) DecisionRequest r) { return service.refuser(id, r); }

    @PutMapping("/{id}/annuler")
    public CongeDto annuler(@PathVariable Long id) { return service.annuler(id); }
}
