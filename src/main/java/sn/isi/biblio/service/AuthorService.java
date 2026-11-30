package sn.isi.biblio.service;

import sn.isi.biblio.dao.*;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {

    private final AuthorDao dao = new AuthorDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();

    public Author create(String lastName, String firstName, String nationality) {
        if (lastName == null || lastName.isBlank()) {
            throw new BusinessRuleException("Le nom de l auteur est obligatoire.");
        }
        return dao.save(new Author(lastName.trim(), firstName, nationality));
    }

    public void update(int id, String lastName, String firstName, String nationality) {
        Author a = dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur " + id + " introuvable."));
        if (lastName != null && !lastName.isBlank()) a.setLastName(lastName.trim());
        a.setFirstName(firstName);
        a.setNationality(nationality);
        dao.update(a);
    }

    public void delete(int id) {
        if (!bookDao.findByAuthor(id).isEmpty()) {
            throw new BusinessRuleException("Suppression refusee : cet auteur a encore des livres.");
        }
        if (!dao.deleteById(id)) {
            throw new BusinessRuleException("Auteur " + id + " introuvable.");
        }
    }

    public List<Author> listAll() { return dao.findAll(); }

    public List<Author> searchByName(String keyword) { return dao.findByLastName(keyword); }

    public List<Book> booksOf(int authorId) { return bookDao.findByAuthor(authorId); }
}
