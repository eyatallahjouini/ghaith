package tn.ghaith.model;

/** A quel moment la photo a ete prise. */
public enum TypePhoto {
    DON("Photo du don"),
    RECUPERATION("Preuve de récupération"),
    LIVRAISON("Preuve de livraison");

    private final String libelle;
    TypePhoto(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
