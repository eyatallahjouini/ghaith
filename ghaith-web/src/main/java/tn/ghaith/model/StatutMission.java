package tn.ghaith.model;

public enum StatutMission {
    EN_COURS("En cours"),
    TERMINEE("Terminée"),
    ANNULEE("Annulée");

    private final String libelle;
    StatutMission(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
