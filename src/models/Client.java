package models;

public class Client {
    private int idClient;
    private String nomClient;
    private String telephone;
    private String adresse;

    public Client() {}

    public Client(int idClient, String nomClient, String telephone, String adresse) {
        this.idClient = idClient;
        this.nomClient = nomClient;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    @Override
    public String toString() {
        return nomClient;
    }
}