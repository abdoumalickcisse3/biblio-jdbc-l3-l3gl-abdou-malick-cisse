package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    private static final String SELECT_DETAIL = """
            SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count,
                   b.total_copies, b.available_copies, b.category_id, b.author_id,
                   c.label AS category_label,
                   a.last_name || ' ' || COALESCE(a.first_name, '') AS author_name
            FROM book b
            JOIN category c ON c.id = b.category_id
            JOIN author   a ON a.id = b.author_id""";

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setPublicationYear((Integer) rs.getObject("publication_year"));
        b.setPublisher(rs.getString("publisher"));
        b.setPageCount((Integer) rs.getObject("page_count"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setCategoryId(rs.getInt("category_id"));
        b.setAuthorId(rs.getInt("author_id"));
        if (hasColumn(rs, "category_label")) b.setCategoryLabel(rs.getString("category_label"));
        if (hasColumn(rs, "author_name")) b.setAuthorName(rs.getString("author_name"));
        return b;
    }

    private boolean hasColumn(ResultSet rs, String name) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            if (name.equalsIgnoreCase(meta.getColumnLabel(i))) return true;
        }
        return false;
    }

    private List<Book> query(String sql, Object... params) {
        List<Book> list = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DaoException("Lecture des livres impossible", ex);
        }
    }

    @Override
    public Book save(Book b) {
        String sql = """
                INSERT INTO book (isbn, title, publication_year, publisher, page_count,
                                  total_copies, available_copies, category_id, author_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setObject(3, b.getPublicationYear());
            ps.setString(4, b.getPublisher());
            ps.setObject(5, b.getPageCount());
            ps.setInt(6, b.getTotalCopies());
            ps.setInt(7, b.getAvailableCopies());
            ps.setInt(8, b.getCategoryId());
            ps.setInt(9, b.getAuthorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) b.setId(keys.getInt(1));
            }
            return b;
        } catch (SQLException ex) {
            throw new DaoException("Ajout du livre impossible", ex);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        return findDetailById(id);
    }

    @Override
    public Optional<Book> findDetailById(int id) {
        List<Book> r = query(SELECT_DETAIL + " WHERE b.id = ?", id);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<Book> findAll() {
        return query(SELECT_DETAIL + " ORDER BY b.title");
    }

    @Override
    public List<Book> search(String keyword) {
        String like = "%" + keyword + "%";
        return query(SELECT_DETAIL + """
                 WHERE LOWER(b.title) LIKE LOWER(?)
                    OR b.isbn LIKE ?
                    OR LOWER(a.last_name) LIKE LOWER(?)
                    OR LOWER(c.label) LIKE LOWER(?)
                 ORDER BY b.title""", like, like, like, like);
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        return query(SELECT_DETAIL + " WHERE b.author_id = ? ORDER BY b.title", authorId);
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        return query(SELECT_DETAIL + " WHERE b.category_id = ? ORDER BY b.title", categoryId);
    }

    @Override
    public boolean hasActiveLoan(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DaoException("Verification des emprunts impossible", ex);
        }
    }

    @Override
    public boolean update(Book b) {
        String sql = """
                UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?,
                       page_count = ?, total_copies = ?, available_copies = ?,
                       category_id = ?, author_id = ?
                WHERE id = ?""";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setObject(3, b.getPublicationYear());
            ps.setString(4, b.getPublisher());
            ps.setObject(5, b.getPageCount());
            ps.setInt(6, b.getTotalCopies());
            ps.setInt(7, b.getAvailableCopies());
            ps.setInt(8, b.getCategoryId());
            ps.setInt(9, b.getAuthorId());
            ps.setInt(10, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Modification du livre impossible", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM book WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DaoException("Suppression du livre impossible", ex);
        }
    }

    @Override
    public void decrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies - 1 "
                   + "WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucun exemplaire disponible pour le livre " + bookId);
            }
        } catch (SQLException ex) {
            throw new DaoException("Decrementation du stock impossible", ex);
        }
    }

    @Override
    public void incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 "
                   + "WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Stock deja au maximum pour le livre " + bookId);
            }
        } catch (SQLException ex) {
            throw new DaoException("Incrementation du stock impossible", ex);
        }
    }

    @Override
    public int availableCopies(Connection cnx, int bookId) {
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT available_copies FROM book WHERE id = ?")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new DaoException("Livre " + bookId + " introuvable");
                return rs.getInt(1);
            }
        } catch (SQLException ex) {
            throw new DaoException("Lecture du stock impossible", ex);
        }
    }
}
