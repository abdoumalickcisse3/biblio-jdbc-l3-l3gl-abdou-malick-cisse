package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LoanService {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int LOAN_DAYS = 14;
    public static final int PENALTY_PER_DAY = 100;

    private final LoanDao loanDao = new LoanDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();

    public Loan borrowBook(int studentId, int bookId) {
        Connection cnx = null;
        try {
            cnx = DatabaseConnection.getConnection();
            cnx.setAutoCommit(false);
            try {
                checkBusinessRules(cnx, studentId, bookId);
                Loan loan = loanDao.save(cnx, new Loan(studentId, bookId));
                bookDao.decrementAvailableCopies(cnx, bookId);
                cnx.commit();
                return loan;
            } catch (RuntimeException ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        } finally {
            close(cnx);
        }
    }

    public int returnBook(int loanId) {
        Connection cnx = null;
        try {
            cnx = DatabaseConnection.getConnection();
            cnx.setAutoCommit(false);
            try {
                Loan loan = loanDao.findActiveById(cnx, loanId).orElseThrow(
                        () -> new BusinessRuleException("Aucun emprunt en cours avec l id " + loanId));

                int penalty = computePenalty(loan.getDueDate());
                loanDao.markReturned(cnx, loanId, penalty);
                bookDao.incrementAvailableCopies(cnx, loan.getBookId());
                cnx.commit();
                return penalty;
            } catch (RuntimeException ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        } finally {
            close(cnx);
        }
    }

    private void checkBusinessRules(Connection cnx, int studentId, int bookId) {
        if (bookDao.availableCopies(cnx, bookId) <= 0) {
            throw new BusinessRuleException("Aucun exemplaire disponible pour ce livre.");
        }
        int active = loanDao.countActiveByStudent(cnx, studentId);
        if (active >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException(
                    "Cet etudiant a deja " + active + " emprunts en cours (maximum "
                    + MAX_ACTIVE_LOANS + ").");
        }
        if (loanDao.countOverdueByStudent(cnx, studentId) > 0) {
            throw new BusinessRuleException("Cet etudiant a au moins un emprunt en retard.");
        }
    }

    private int computePenalty(LocalDate dueDate) {
        long late = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        return late > 0 ? (int) (late * PENALTY_PER_DAY) : 0;
    }

    private void close(Connection cnx) {
        if (cnx == null) return;
        try {
            cnx.setAutoCommit(true);
            cnx.close();
        } catch (SQLException ignored) {
        }
    }

    public List<Loan> listActive()  { return loanDao.findActive(); }

    public List<Loan> listOverdue() { return loanDao.findOverdue(); }
}
