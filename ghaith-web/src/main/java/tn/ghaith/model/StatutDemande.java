package tn.ghaith.model;

/** Etat d'une demande de don. */
public enum StatutDemande {
    EN_ATTENTE("En attente"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée");

    private final String libelle;
    StatutDemande(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
