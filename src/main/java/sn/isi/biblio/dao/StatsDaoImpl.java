package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    private List<String> lines(String sql, String format, Object... params) {
        List<String> out = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(String.format(format, rs.getString(1), rs.getLong(2)));
            }
            return out;
        } catch (SQLException ex) {
            throw new DaoException("Calcul des statistiques impossible", ex);
        }
    }

    @Override
    public List<String> topBorrowedBooks(int limit) {
        return lines("""
                SELECT b.title, COUNT(l.id) AS nb
                FROM book b JOIN loan l ON l.book_id = b.id
                GROUP BY b.id, b.title
                ORDER BY nb DESC, b.title
                LIMIT ?""", "  %-45s %d emprunt(s)", limit);
    }

    @Override
    public List<String> loansByCategory() {
        return lines("""
                SELECT c.label, COUNT(l.id) AS nb
                FROM category c
                LEFT JOIN book b ON b.category_id = c.id
                LEFT JOIN loan l ON l.book_id = b.id
                GROUP BY c.id, c.label
                ORDER BY nb DESC, c.label""", "  %-45s %d emprunt(s)");
    }

    @Override
    public List<String> topActiveStudents(int limit) {
        return lines("""
                SELECT s.last_name || ' ' || s.first_name AS nom, COUNT(l.id) AS nb
                FROM student s JOIN loan l ON l.student_id = s.id
                GROUP BY s.id, nom
                ORDER BY nb DESC, nom
                LIMIT ?""", "  %-45s %d emprunt(s)", limit);
    }

    @Override
    public String occupancyRate() {
        String sql = """
                SELECT SUM(total_copies - available_copies) AS empruntes,
                       SUM(total_copies)                    AS total,
                       ROUND(100.0 * SUM(total_copies - available_copies)
                             / NULLIF(SUM(total_copies), 0), 2) AS taux
                FROM book""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) return "  aucune donnee";
            return String.format("  %d exemplaires empruntes sur %d  ->  %s %%",
                    rs.getLong("empruntes"), rs.getLong("total"), rs.getBigDecimal("taux"));
        } catch (SQLException ex) {
            throw new DaoException("Calcul du taux d occupation impossible", ex);
        }
    }
}
