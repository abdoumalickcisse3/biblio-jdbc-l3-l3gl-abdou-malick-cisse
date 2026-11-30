package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;

import java.util.List;

public class StatsService {

    private final StatsDao dao = new StatsDaoImpl();

    public List<String> topBooks()    { return dao.topBorrowedBooks(5); }
    public List<String> byCategory()  { return dao.loansByCategory(); }
    public List<String> topStudents() { return dao.topActiveStudents(5); }
    public String occupancy()         { return dao.occupancyRate(); }
}
