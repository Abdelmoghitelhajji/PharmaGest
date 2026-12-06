package models;

import java.sql.Timestamp;

public class Vente {
    private int idVente;
    private Timestamp dateVente;
    private double montantTotal;
    private int idUtilisateur;
    private int idClient;

    public Vente() {}

    public Vente(int idVente, Timestamp dateVente, double montantTotal, int idUtilisateur, int idClient) {
        this.idVente = idVente;
        this.dateVente = dateVente;
        this.montantTotal = montantTotal;
        this.idUtilisateur = idUtilisateur;
        this.idClient = idClient;
    }

    public int getIdVente() { return idVente; }
    public void setIdVente(int idVente) { this.idVente = idVente; }

    public Timestamp getDateVente() { return dateVente; }
    public void setDateVente(Timestamp dateVente) { this.dateVente = dateVente; }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
}