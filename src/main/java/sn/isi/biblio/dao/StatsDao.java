package sn.isi.biblio.dao;

import java.util.List;

public interface StatsDao {
    List<String> topBorrowedBooks(int limit);
    List<String> loansByCategory();
    List<String> topActiveStudents(int limit);
    String occupancyRate();
}
