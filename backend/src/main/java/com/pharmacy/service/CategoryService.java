package com.pharmacy.service;
import com.pharmacy.entity.Category;
import com.pharmacy.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @Transactional
public class CategoryService {
    private final CategoryRepository repo;
    private final ActivityLogService log;

    public CategoryService(CategoryRepository repo, ActivityLogService log) {
        this.repo = repo; this.log = log;
    }

    public List<Category> getAll() { return repo.findAll(); }

    public Category findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Category not found: " + id));
    }

    public Category save(Category c) {
        boolean isNew = c.getId() == null;
        Category saved = repo.save(c);
        log.log(isNew ? "CATEGORY_ADDED" : "CATEGORY_UPDATED", "CATEGORY", saved.getName(),
            isNew ? "New category created" : "Category updated");
        return saved;
    }

    public void delete(Long id) {
        Category c = findById(id);
        repo.deleteById(id);
        log.log("CATEGORY_DELETED", "CATEGORY", c.getName(), "Category removed");
    }

    public boolean existsByName(String name) { return repo.existsByNameIgnoreCase(name); }
}
