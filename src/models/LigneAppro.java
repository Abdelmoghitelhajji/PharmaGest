package models;

public class LigneAppro {
    private int idAppro;
    private int idMedicament;
    private String nomMedicament; // Utile pour l'affichage dans le tableau
    private int quantiteRecue;
    private double prixAchat;

    public LigneAppro() {}

    public LigneAppro(int idAppro, int idMedicament, String nomMedicament, int quantiteRecue, double prixAchat) {
        this.idAppro = idAppro;
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.quantiteRecue = quantiteRecue;
        this.prixAchat = prixAchat;
    }

    public int getIdAppro() { return idAppro; }
    public void setIdAppro(int idAppro) { this.idAppro = idAppro; }

    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }

    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    public int getQuantiteRecue() { return quantiteRecue; }
    public void setQuantiteRecue(int quantiteRecue) { this.quantiteRecue = quantiteRecue; }

    public double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(double prixAchat) { this.prixAchat = prixAchat; }

    public double getSousTotal() {
        return quantiteRecue * prixAchat;
    }
}