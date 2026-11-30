package sn.isi.biblio;

import org.junit.jupiter.api.Test;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.service.LoanService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private int availableCopies(int bookId) throws SQLException {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     "SELECT available_copies FROM book WHERE id = ?")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "livre " + bookId + " absent");
                return rs.getInt(1);
            }
        }
    }

    private int countLoans() throws SQLException {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM loan");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    void empruntRefuse_laisseLaBaseIntacte() throws SQLException {

        final int studentId = 12;
        final int bookId = 1;

        int copiesAvant = availableCopies(bookId);
        int loansAvant = countLoans();

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> new LoanService().borrowBook(studentId, bookId));
        assertTrue(ex.getMessage().toLowerCase().contains("retard"), ex.getMessage());

        assertEquals(copiesAvant, availableCopies(bookId), "le stock ne doit pas bouger");
        assertEquals(loansAvant, countLoans(), "aucun emprunt ne doit etre insere");
    }

    @Test
    void empruntAccepte_decrementeLeStock() throws SQLException {

        final int studentId = 10;
        final int bookId = 1;

        int copiesAvant = availableCopies(bookId);
        var loan = new LoanService().borrowBook(studentId, bookId);

        assertNotNull(loan.getId());
        assertEquals(copiesAvant - 1, availableCopies(bookId));

        new LoanService().returnBook(loan.getId());
        assertEquals(copiesAvant, availableCopies(bookId), "le retour doit restaurer le stock");
    }
}
