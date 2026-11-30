package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    private static final String SELECT_DETAIL = """
            SELECT l.id, l.student_id, l.book_id, l.loan_date, l.due_date, l.return_date, l.penalty,
                   s.last_name || ' ' || s.first_name AS student_name,
                   b.title AS book_title
            FROM loan l
            JOIN student s ON s.id = l.student_id
            JOIN book    b ON b.id = l.book_id""";

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setStudentId(rs.getInt("student_id"));
        l.setBookId(rs.getInt("book_id"));
        l.setLoanDate(rs.getObject("loan_date", LocalDate.class));
        l.setDueDate(rs.getObject("due_date", LocalDate.class));
        l.setReturnDate(rs.getObject("return_date", LocalDate.class));
        l.setPenalty(rs.getInt("penalty"));
        try {
            l.setStudentName(rs.getString("student_name"));
            l.setBookTitle(rs.getString("book_title"));
        } catch (SQLException ignored) {
        }
        return l;
    }

    private List<Loan> query(String sql, Object... params) {
        List<Loan> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DaoException("Lecture des emprunts impossible", ex);
        }
    }

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException ex) {
            throw new DaoException("Enregistrement de l emprunt impossible", ex);
        }
    }

    @Override
    public Loan save(Connection cnx, Loan loan) {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getStudentId());
            ps.setInt(2, loan.getBookId());
            ps.setObject(3, loan.getLoanDate());
            ps.setObject(4, loan.getDueDate());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) loan.setId(keys.getInt(1));
            }
            return loan;
        } catch (SQLException ex) {
            throw new DaoException("Enregistrement de l emprunt impossible", ex);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        List<Loan> r = query(SELECT_DETAIL + " WHERE l.id = ?", id);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public Optional<Loan> findActiveById(Connection cnx, int loanId) {
        String sql = "SELECT id, student_id, book_id, loan_date, due_date, return_date, penalty "
                   + "FROM loan WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Lecture de l emprunt impossible", ex);
        }
    }

    @Override
    public List<Loan> findAll() {
        return query(SELECT_DETAIL + " ORDER BY l.loan_date DESC");
    }

    @Override
    public List<Loan> findActive() {
        return query(SELECT_DETAIL + " WHERE l.return_date IS NULL ORDER BY l.due_date");
    }

    @Override
    public List<Loan> findOverdue() {
        return query(SELECT_DETAIL
                + " WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date");
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        return query(SELECT_DETAIL + " WHERE l.student_id = ? ORDER BY l.loan_date DESC", studentId);
    }

    @Override
    public int countActiveByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL",
                studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? "
                + "AND return_date IS NULL AND due_date < CURRENT_DATE", studentId);
    }

    private int count(Connection cnx, String sql, int param) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Comptage des emprunts impossible", ex);
        }
    }

    @Override
    public boolean markReturned(Connection cnx, int loanId, int penalty) {
        String sql = "UPDATE loan SET return_date = CURRENT_DATE, penalty = ? "
                   + "WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, penalty);
            ps.setInt(2, loanId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Enregistrement du retour impossible", ex);
        }
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET student_id = ?, book_id = ?, loan_date = ?, "
                   + "due_date = ?, return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, loan.getStudentId());
            ps.setInt(2, loan.getBookId());
            ps.setObject(3, loan.getLoanDate());
            ps.setObject(4, loan.getDueDate());
            ps.setObject(5, loan.getReturnDate());
            ps.setInt(6, loan.getPenalty());
            ps.setInt(7, loan.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Modification de l emprunt impossible", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM loan WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Suppression de l emprunt impossible", ex);
        }
    }
}
