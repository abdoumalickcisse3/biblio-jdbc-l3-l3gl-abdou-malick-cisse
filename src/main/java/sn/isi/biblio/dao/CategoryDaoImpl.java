package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    private Category mapRow(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setLabel(rs.getString("label"));
        return c;
    }

    @Override
    public Category save(Category entity) {
        String sql = "INSERT INTO category (label) VALUES (?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getLabel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) entity.setId(keys.getInt(1));
            }
            return entity;
        } catch (SQLException ex) {
            throw new DaoException("Ajout de la categorie impossible", ex);
        }
    }

    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT id, label FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Lecture de la categorie impossible", ex);
        }
    }

    @Override
    public Optional<Category> findByLabel(String label) {
        String sql = "SELECT id, label FROM category WHERE LOWER(label) = LOWER(?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, label);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Recherche de la categorie impossible", ex);
        }
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT id, label FROM category ORDER BY label";
        List<Category> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException ex) {
            throw new DaoException("Liste des categories impossible", ex);
        }
    }

    @Override
    public List<Category> findAllWithBookCount() {
        String sql = """
                SELECT c.id, c.label, COUNT(b.id) AS book_count
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                GROUP BY c.id, c.label
                ORDER BY c.label""";
        List<Category> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = mapRow(rs);
                c.setBookCount(rs.getInt("book_count"));
                list.add(c);
            }
            return list;
        } catch (SQLException ex) {
            throw new DaoException("Statistiques des categories impossibles", ex);
        }
    }

    @Override
    public int countBooks(int categoryId) {
        String sql = "SELECT COUNT(*) FROM book WHERE category_id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Comptage des livres impossible", ex);
        }
    }

    @Override
    public boolean update(Category entity) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, entity.getLabel());
            ps.setInt(2, entity.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Modification de la categorie impossible", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Suppression de la categorie impossible", ex);
        }
    }
}
