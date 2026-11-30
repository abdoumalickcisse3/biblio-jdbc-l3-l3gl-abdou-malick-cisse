package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface LoanDao extends GenericDao<Loan, Integer> {
    List<Loan> findActive();
    List<Loan> findOverdue();
    List<Loan> findByStudent(int studentId);

    Loan save(Connection cnx, Loan loan);
    int countActiveByStudent(Connection cnx, int studentId);
    int countOverdueByStudent(Connection cnx, int studentId);
    Optional<Loan> findActiveById(Connection cnx, int loanId);
    boolean markReturned(Connection cnx, int loanId, int penalty);
}
