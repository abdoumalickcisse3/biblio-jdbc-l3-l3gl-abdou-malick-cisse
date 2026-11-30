package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String COLS =
            "id, student_number, last_name, first_name, email, program, level";

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNumber(rs.getString("student_number"));
        s.setLastName(rs.getString("last_name"));
        s.setFirstName(rs.getString("first_name"));
        s.setEmail(rs.getString("email"));
        s.setProgram(rs.getString("program"));
        s.setLevel(rs.getString("level"));
        return s;
    }

    @Override
    public Student save(Student s) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setId(keys.getInt(1));
            }
            return s;
        } catch (SQLException ex) {
            throw new DaoException("Ajout de l etudiant impossible", ex);
        }
    }

    private Optional<Student> findOne(String sql, Object param) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DaoException("Lecture de l etudiant impossible", ex);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        return findOne("SELECT " + COLS + " FROM student WHERE id = ?", id);
    }

    @Override
    public Optional<Student> findByStudentNumber(String number) {
        return findOne("SELECT " + COLS + " FROM student WHERE student_number = ?", number);
    }

    @Override
    public List<Student> findAll() {
        return list("SELECT " + COLS + " FROM student ORDER BY last_name, first_name");
    }

    @Override
    public List<Student> findByLastName(String keyword) {
        return list("SELECT " + COLS + " FROM student WHERE LOWER(last_name) LIKE LOWER(?) "
                  + "ORDER BY last_name", "%" + keyword + "%");
    }

    private List<Student> list(String sql, Object... params) {
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException ex) {
            throw new DaoException("Liste des etudiants impossible", ex);
        }
    }

    @Override
    public boolean update(Student s) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, "
                   + "email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Modification de l etudiant impossible", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM student WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Suppression de l etudiant impossible", ex);
        }
    }
}
