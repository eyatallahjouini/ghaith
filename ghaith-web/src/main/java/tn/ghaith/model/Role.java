package tn.ghaith.model;

/** Les deux profils de compte. Le beneficiaire n'a pas de compte (lien secret). */
public enum Role {
    UTILISATEUR("Utilisateur"),
    ADMIN("Administrateur");

    private final String libelle;
    Role(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
