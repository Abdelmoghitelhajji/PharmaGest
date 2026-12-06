package dao;

import database.DatabaseConnection;
import models.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<Client> listerTous() {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM CLIENT";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Client(
                        rs.getInt("id_client"),
                        rs.getString("nom_client"),
                        rs.getString("telephone"),
                        rs.getString("adresse")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean ajouter(Client c) {
        String sql = "INSERT INTO CLIENT (nom_client, telephone, adresse) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getAdresse());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean modifier(Client c) {
        String sql = "UPDATE CLIENT SET nom_client=?, telephone=?, adresse=? WHERE id_client=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient());
            ps.setString(2, c.getTelephone());
            ps.setString(3, c.getAdresse());
            ps.setInt(4, c.getIdClient());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean supprimer(int id) {
        String sql = "DELETE FROM CLIENT WHERE id_client=?";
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