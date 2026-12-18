package tn.amenbank.rh.model;

public enum TypeConge {
    ANNUEL(true), MALADIE(false), MATERNITE(false), PATERNITE(false), EXCEPTIONNEL(false), SANS_SOLDE(false);

    private final boolean deduitDuSolde;
    TypeConge(boolean d) { this.deduitDuSolde = d; }
    public boolean isDeduitDuSolde() { return deduitDuSolde; }
}
