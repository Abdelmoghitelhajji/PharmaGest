package dao;

import database.DatabaseConnection;
import models.Medicament;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    public List<Medicament> listerTous() {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM MEDICAMENT ORDER BY nom_medicament ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(extraireMedicament(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public List<Medicament> rechercherParNom(String motCle) {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM MEDICAMENT WHERE nom_medicament LIKE ? ORDER BY nom_medicament ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(extraireMedicament(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public List<Medicament> listerAlertesStock() {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM MEDICAMENT WHERE quantite_stock <= seuil_minimal";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(extraireMedicament(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean ajouter(Medicament m) {
        String sql = "INSERT INTO MEDICAMENT (nom_medicament, description, prix_unitaire, quantite_stock, date_expiration, seuil_minimal) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomMedicament());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrixUnitaire());
            ps.setInt(4, m.getQuantiteStock());
            ps.setDate(5, m.getDateExpiration());
            ps.setInt(6, m.getSeuilMinimal());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifier(Medicament m) {
        String sql = "UPDATE MEDICAMENT SET nom_medicament=?, description=?, prix_unitaire=?, quantite_stock=?, date_expiration=?, seuil_minimal=? WHERE id_medicament=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNomMedicament());
            ps.setString(2, m.getDescription());
            ps.setDouble(3, m.getPrixUnitaire());
            ps.setInt(4, m.getQuantiteStock());
            ps.setDate(5, m.getDateExpiration());
            ps.setInt(6, m.getSeuilMinimal());
            ps.setInt(7, m.getIdMedicament());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimer(int id) {
        String sql = "DELETE FROM MEDICAMENT WHERE id_medicament=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Medicament extraireMedicament(ResultSet rs) throws SQLException {
        return new Medicament(
                rs.getInt("id_medicament"),
                rs.getString("nom_medicament"),
                rs.getString("description"),
                rs.getDouble("prix_unitaire"),
                rs.getInt("quantite_stock"),
                rs.getDate("date_expiration"),
                rs.getInt("seuil_minimal")
        );
    }
}