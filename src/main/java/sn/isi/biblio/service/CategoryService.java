package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.List;

public class CategoryService {

    private final CategoryDao dao = new CategoryDaoImpl();

    public Category create(String label) {
        requireLabel(label);
        dao.findByLabel(label).ifPresent(c -> {
            throw new BusinessRuleException("La categorie \"" + label + "\" existe deja.");
        });
        return dao.save(new Category(label.trim()));
    }

    public void rename(int id, String label) {
        requireLabel(label);
        Category c = dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Categorie " + id + " introuvable."));
        dao.findByLabel(label).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new BusinessRuleException("Une autre categorie porte deja ce libelle.");
            }
        });
        c.setLabel(label.trim());
        dao.update(c);
    }

    public void delete(int id) {
        int books = dao.countBooks(id);
        if (books > 0) {
            throw new BusinessRuleException(
                    "Suppression refusee : cette categorie contient encore " + books + " livre(s).");
        }
        if (!dao.deleteById(id)) {
            throw new BusinessRuleException("Categorie " + id + " introuvable.");
        }
    }

    public List<Category> listWithBookCount() {
        return dao.findAllWithBookCount();
    }

    private void requireLabel(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessRuleException("Le libelle est obligatoire.");
        }
    }
}
