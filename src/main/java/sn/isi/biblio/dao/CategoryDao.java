package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends GenericDao<Category, Integer> {
    List<Category> findAllWithBookCount();
    int countBooks(int categoryId);
    Optional<Category> findByLabel(String label);
}
