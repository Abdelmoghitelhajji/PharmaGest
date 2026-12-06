package dao;

import database.DatabaseConnection;
import models.Fournisseur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    public List<Fournisseur> listerTous() {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM FOURNISSEUR";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Fournisseur(
                        rs.getInt("id_fournisseur"),
                        rs.getString("nom_fournisseur"),
                        rs.getString("telephone"),
                        rs.getString("adresse"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean ajouter(Fournisseur f) {
        String sql = "INSERT INTO FOURNISSEUR (nom_fournisseur, telephone, adresse, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getAdresse());
            ps.setString(4, f.getEmail());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifier(Fournisseur f) {
        String sql = "UPDATE FOURNISSEUR SET nom_fournisseur=?, telephone=?, adresse=?, email=? WHERE id_fournisseur=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur());
            ps.setString(2, f.getTelephone());
            ps.setString(3, f.getAdresse());
            ps.setString(4, f.getEmail());
            ps.setInt(5, f.getIdFournisseur());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimer(int id) {
        String sql = "DELETE FROM FOURNISSEUR WHERE id_fournisseur=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}