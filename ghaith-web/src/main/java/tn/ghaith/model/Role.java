package tn.ghaith.model;

/** Les deux profils de compte. Un utilisateur peut donner, transporter et demander un don. */
public enum Role {
    UTILISATEUR("Utilisateur"),
    ADMIN("Administrateur");

    private final String libelle;
    Role(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
