package models;

public class Fournisseur {
    private int idFournisseur;
    private String nomFournisseur;
    private String telephone;
    private String adresse;
    private String email;

    public Fournisseur() {}

    public Fournisseur(int idFournisseur, String nomFournisseur, String telephone, String adresse, String email) {
        this.idFournisseur = idFournisseur;
        this.nomFournisseur = nomFournisseur;
        this.telephone = telephone;
        this.adresse = adresse;
        this.email = email;
    }

    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }

    public String getNomFournisseur() { return nomFournisseur; }
    public void setNomFournisseur(String nomFournisseur) { this.nomFournisseur = nomFournisseur; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return nomFournisseur;
    }
}