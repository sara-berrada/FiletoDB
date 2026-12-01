package com.edi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDao {

    private static final String URL = "jdbc:sqlite:edi.db"; //adresse de la base : le fichier edi.db , cree automatiquement 

    public ProduitDao() {
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS produit (    
                        id INTEGER PRIMARY KEY,
                        nom TEXT NOT NULL,
                        prix REAL NOT NULL,
                        description TEXT
                    )""");
        } catch (SQLException e) {
            throw new RuntimeException("Initialisation de la base impossible", e);
        }
    }

    /** Etape 3 : persister tous les produits dans UNE transaction (tout ou rien). */
    public void saveAll(List<Produit> produits) throws SQLException {
        String sql = "INSERT OR REPLACE INTO produit(id, nom, prix, description) VALUES (?,?,?,?)";
        try (Connection c = DriverManager.getConnection(URL)) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Produit p : produits) {
                    ps.setInt(1, p.getId());
                    ps.setString(2, p.getNom());
                    ps.setDouble(3, p.getPrix());
                    ps.setString(4, p.getDescription());
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Produit> findAll() throws SQLException {
        List<Produit> list = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, nom, prix, description FROM produit ORDER BY id")) {
            while (rs.next()) {
                list.add(new Produit(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getString(4)));
            }
        }
        return list;
    }
}
