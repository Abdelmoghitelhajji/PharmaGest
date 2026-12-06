package dao;

import database.DatabaseConnection;
import models.Approvisionnement;
import models.LigneAppro;

import java.sql.*;
import java.util.List;

public class ApprovisionnementDAO {

    public boolean enregistrerApprovisionnement(Approvisionnement appro, List<LigneAppro> lignes) {
        String sqlAppro = "INSERT INTO APPROVISIONNEMENT (id_fournisseur) VALUES (?)";
        String sqlRecevoir = "INSERT INTO RECEVOIR (id_appro, id_medicament, quantite_recue, prix_achat) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE MEDICAMENT SET quantite_stock = quantite_stock + ? WHERE id_medicament = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Démarrer la transaction

            // 1. Insertion dans APPROVISIONNEMENT
            int idApproGenere = -1;
            try (PreparedStatement psAppro = conn.prepareStatement(sqlAppro, Statement.RETURN_GENERATED_KEYS)) {
                psAppro.setInt(1, appro.getIdFournisseur());
                psAppro.executeUpdate();

                ResultSet rs = psAppro.getGeneratedKeys();
                if (rs.next()) {
                    idApproGenere = rs.getInt(1);
                }
            }

            // 2. Insertion dans RECEVOIR et incrémentation du stock
            try (PreparedStatement psRecevoir = conn.prepareStatement(sqlRecevoir);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {

                for (LigneAppro ligne : lignes) {
                    psRecevoir.setInt(1, idApproGenere);
                    psRecevoir.setInt(2, ligne.getIdMedicament());
                    psRecevoir.setInt(3, ligne.getQuantiteRecue());
                    psRecevoir.setDouble(4, ligne.getPrixAchat());
                    psRecevoir.addBatch();

                    psStock.setInt(1, ligne.getQuantiteRecue());
                    psStock.setInt(2, ligne.getIdMedicament());
                    psStock.addBatch();
                }
                psRecevoir.executeBatch();
                psStock.executeBatch();
            }

            conn.commit(); // Valider la transaction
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
}