package tn.amenbank.rh.model;

import java.time.LocalTime;

public enum Shift {
    MATIN(LocalTime.of(8, 0), LocalTime.of(14, 0)),
    APRES_MIDI(LocalTime.of(12, 0), LocalTime.of(18, 0)),
    JOURNEE(LocalTime.of(8, 0), LocalTime.of(17, 0)),
    TELETRAVAIL(LocalTime.of(8, 30), LocalTime.of(17, 30)),
    REPOS(null, null);

    private final LocalTime debut, fin;
    Shift(LocalTime d, LocalTime f) { debut = d; fin = f; }
    public LocalTime getDebut() { return debut; }
    public LocalTime getFin() { return fin; }
}
