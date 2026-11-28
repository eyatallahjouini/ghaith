package tn.ghaith.model;

/**
 * Type de vehicule. La regle de transport porte sur le POIDS :
 * un don de 400 kg ne peut pas partir dans un vehicule qui porte 200 kg (voir DonService.accepterMission).
 * capaciteMax sert seulement a refuser une capacite declaree absurde (une moto qui porterait 2 tonnes).
 */
public enum TypeVehicule {
    MOTO("Moto", 50),
    VOITURE("Voiture", 500),
    CAMIONNETTE("Camionnette", 1500),
    CAMION("Camion", 20000);

    private final String libelle;
    /** Charge maximale (kg) qu'on accepte de declarer pour ce type. */
    private final int capaciteMax;

    TypeVehicule(String libelle, int capaciteMax) {
        this.libelle = libelle;
        this.capaciteMax = capaciteMax;
    }

    public String getLibelle() { return libelle; }
    public int getCapaciteMax() { return capaciteMax; }
}
