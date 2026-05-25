package com.pharmacy.service;
import com.pharmacy.entity.Supplier;
import com.pharmacy.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @Transactional
public class SupplierService {
    private final SupplierRepository repo;
    private final ActivityLogService log;

    public SupplierService(SupplierRepository repo, ActivityLogService log) {
        this.repo = repo; this.log = log;
    }

    public List<Supplier> getAll() { return repo.findAll(); }

    public Supplier findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Supplier not found: " + id));
    }

    public Supplier save(Supplier s) {
        boolean isNew = s.getId() == null;
        Supplier saved = repo.save(s);
        log.log(isNew ? "SUPPLIER_ADDED" : "SUPPLIER_UPDATED", "SUPPLIER", saved.getName(),
            isNew ? "New supplier added" : "Supplier details updated");
        return saved;
    }

    public void delete(Long id) {
        Supplier s = findById(id);
        repo.deleteById(id);
        log.log("SUPPLIER_DELETED", "SUPPLIER", s.getName(), "Supplier removed from system");
    }
}
