package models;

import java.sql.Date;

public class Medicament {
    private int idMedicament;
    private String nomMedicament;
    private String description;
    private double prixUnitaire;
    private int quantiteStock;
    private Date dateExpiration;
    private int seuilMinimal;

    public Medicament() {}

    public Medicament(int idMedicament, String nomMedicament, String description, double prixUnitaire, int quantiteStock, Date dateExpiration, int seuilMinimal) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.description = description;
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
        this.dateExpiration = dateExpiration;
        this.seuilMinimal = seuilMinimal;
    }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }

    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }

    public Date getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Date dateExpiration) { this.dateExpiration = dateExpiration; }

    public int getSeuilMinimal() { return seuilMinimal; }
    public void setSeuilMinimal(int seuilMinimal) { this.seuilMinimal = seuilMinimal; }

    @Override
    public String toString() {
        return nomMedicament + " - " + prixUnitaire + " DH (Stock: " + quantiteStock + ")";
    }
}