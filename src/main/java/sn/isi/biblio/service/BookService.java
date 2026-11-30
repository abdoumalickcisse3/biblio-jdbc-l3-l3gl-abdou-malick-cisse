package sn.isi.biblio.service;

import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Book;

import java.util.List;

public class BookService {

    private final BookDao dao = new BookDaoImpl();

    public Book create(String isbn, String title, Integer year, String publisher,
                       Integer pages, int totalCopies, int categoryId, int authorId) {
        if (isbn == null || isbn.isBlank())   throw new BusinessRuleException("ISBN obligatoire.");
        if (title == null || title.isBlank()) throw new BusinessRuleException("Titre obligatoire.");
        if (totalCopies < 0) throw new BusinessRuleException("Le nombre d exemplaires doit etre positif.");
        if (pages != null && pages <= 0) throw new BusinessRuleException("Le nombre de pages doit etre positif.");
        return dao.save(new Book(isbn.trim(), title.trim(), year, publisher, pages,
                totalCopies, totalCopies, categoryId, authorId));
    }

    public void delete(int id) {
        if (dao.hasActiveLoan(id)) {
            throw new BusinessRuleException("Suppression refusee : un emprunt est en cours sur ce livre.");
        }
        if (!dao.deleteById(id)) throw new BusinessRuleException("Livre " + id + " introuvable.");
    }

    public Book detail(int id) {
        return dao.findDetailById(id)
                .orElseThrow(() -> new BusinessRuleException("Livre " + id + " introuvable."));
    }

    public List<Book> listAll() { return dao.findAll(); }

    public List<Book> search(String keyword) { return dao.search(keyword); }
}
