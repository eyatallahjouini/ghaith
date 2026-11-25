package tn.ghaith.model;

public enum TypeVehicule {
    MOTO("Moto", 1),
    VOITURE("Voiture", 2),
    CAMIONNETTE("Camionnette", 3),
    CAMION("Camion", 4);

    private final String libelle;
    /** Plus le niveau est grand, plus le vehicule peut transporter de gros dons. */
    private final int niveau;

    TypeVehicule(String libelle, int niveau) {
        this.libelle = libelle;
        this.niveau = niveau;
    }

    public String getLibelle() { return libelle; }
    public int getNiveau() { return niveau; }

    /** Regle metier : une moto ne peut pas transporter une armoire. */
    public boolean peutTransporter(TypeVehicule minimumDemande) {
        return this.niveau >= minimumDemande.niveau;
    }
}
