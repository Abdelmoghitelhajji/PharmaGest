package models;

public class LigneVente {
    private int idVente;
    private int idMedicament;
    private String nomMedicament; // Utile pour l'affichage dans le panier JTable
    private int quantiteVendue;
    private double prixVente;

    public LigneVente() {}

    public LigneVente(int idVente, int idMedicament, String nomMedicament, int quantiteVendue, double prixVente) {
        this.idVente = idVente;
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantiteVendue = quantiteVendue;
        this.prixVente = prixVente;
    }

    public int getIdVente() { return idVente; }
    public void setIdVente(int idVente) { this.idVente = idVente; }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }

    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    public int getQuantiteVendue() { return quantiteVendue; }
    public void setQuantiteVendue(int quantiteVendue) { this.quantiteVendue = quantiteVendue; }

    public double getPrixVente() { return prixVente; }
    public void setPrixVente(double prixVente) { this.prixVente = prixVente; }

    public double getSousTotal() {
        return quantiteVendue * prixVente;
    }
}