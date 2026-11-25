package tn.ghaith.model;

public enum CategorieDon {
    ALIMENTAIRE("Alimentaire"),
    VETEMENTS("Vêtements"),
    MEUBLES("Meubles"),
    ELECTROMENAGER("Électroménager"),
    FOURNITURES_SCOLAIRES("Fournitures scolaires"),
    MATERIEL_MEDICAL("Matériel médical"),
    JOUETS("Jouets"),
    AUTRE("Autre");

    private final String libelle;
    CategorieDon(String libelle) { this.libelle = libelle; }
    public String getLibelle() { return libelle; }
}
