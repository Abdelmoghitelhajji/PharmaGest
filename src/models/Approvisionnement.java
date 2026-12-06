package models;

import java.sql.Timestamp;

public class Approvisionnement {
    private int idAppro;
    private Timestamp dateAppro;
    private int idFournisseur;

    public Approvisionnement() {}

    public Approvisionnement(int idAppro, Timestamp dateAppro, int idFournisseur) {
        this.idAppro = idAppro;
        this.dateAppro = dateAppro;
        this.idFournisseur = idFournisseur;
    }

    public int getIdAppro() { return idAppro; }
    public void setIdAppro(int idAppro) { this.idAppro = idAppro; }

    public Timestamp getDateAppro() { return dateAppro; }
    public void setDateAppro(Timestamp dateAppro) { this.dateAppro = dateAppro; }

    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
}