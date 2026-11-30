package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {
    Optional<Book> findDetailById(int id);
    List<Book> search(String keyword);
    List<Book> findByAuthor(int authorId);
    List<Book> findByCategory(int categoryId);
    boolean hasActiveLoan(int bookId);

    void decrementAvailableCopies(Connection cnx, int bookId);
    void incrementAvailableCopies(Connection cnx, int bookId);
    int availableCopies(Connection cnx, int bookId);
}
