package dao;

import database.DatabaseConnection;
import models.LigneVente;
import models.Vente;

import java.sql.*;
import java.util.List;

public class VenteDAO {

    public boolean enregistrerVente(Vente vente, List<LigneVente> lignes) {
        String sqlVente = "INSERT INTO VENTE (montant_total, id_utilisateur, id_client) VALUES (?, ?, ?)";
        String sqlContenir = "INSERT INTO CONTENIR (id_vente, id_medicament, quantite_vendue, prix_vente) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE MEDICAMENT SET quantite_stock = quantite_stock - ? WHERE id_medicament = ? AND quantite_stock >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Démarrer la transaction

            // 1. Insertion dans VENTE et récupération de l'ID généré
            int idVenteGenere = -1;
            try (PreparedStatement psVente = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                psVente.setDouble(1, vente.getMontantTotal());
                psVente.setInt(2, vente.getIdUtilisateur());
                psVente.setInt(3, vente.getIdClient());
                psVente.executeUpdate();

                ResultSet rs = psVente.getGeneratedKeys();
                if (rs.next()) {
                    idVenteGenere = rs.getInt(1);
                }
            }

            // 2. Insertion des lignes dans CONTENIR et mise à jour du stock
            try (PreparedStatement psContenir = conn.prepareStatement(sqlContenir);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {

                for (LigneVente ligne : lignes) {
                    // Vérifier et décrémenter le stock
                    psStock.setInt(1, ligne.getQuantiteVendue());
                    psStock.setInt(2, ligne.getIdMedicament());
                    psStock.setInt(3, ligne.getQuantiteVendue());
                    int rowsUpdated = psStock.executeUpdate();

                    if (rowsUpdated == 0) {
                        conn.rollback(); // Stock insuffisant -> annuler toute la vente
                        return false;
                    }

                    // Insérer dans CONTENIR
                    psContenir.setInt(1, idVenteGenere);
                    psContenir.setInt(2, ligne.getIdMedicament());
                    psContenir.setInt(3, ligne.getQuantiteVendue());
                    psContenir.setDouble(4, ligne.getPrixVente());
                    psContenir.addBatch();
                }
                psContenir.executeBatch();
            }

            conn.commit(); // Valider toute la transaction
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public double getChiffreAffairesJour() {
        String sql = "SELECT COALESCE(SUM(montant_total), 0) AS ca FROM VENTE WHERE DATE(date_vente) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble("ca");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getNombreVentesJour() {
        String sql = "SELECT COUNT(*) AS nb FROM VENTE WHERE DATE(date_vente) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("nb");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}