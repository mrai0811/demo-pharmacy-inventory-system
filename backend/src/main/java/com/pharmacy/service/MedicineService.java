package com.pharmacy.service;
import com.pharmacy.entity.Medicine;
import com.pharmacy.repository.MedicineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service @Transactional
public class MedicineService {
    private final MedicineRepository repo;
    private final ActivityLogService log;

    public MedicineService(MedicineRepository repo, ActivityLogService log) {
        this.repo = repo; this.log = log;
    }

    public List<Medicine> getAll() { return repo.findAll(); }

    public Medicine findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Medicine not found: " + id));
    }

    public List<Medicine> search(String name) { return repo.findByNameContainingIgnoreCase(name); }

    public List<Medicine> getLowStock(int threshold) { return repo.findByStockQuantityLessThan(threshold); }

    public List<Medicine> getExpiringSoon() {
        return repo.findExpiringSoon(LocalDate.now(), LocalDate.now().plusDays(30));
    }

    public List<Medicine> getExpired() { return repo.findByExpiryDateBefore(LocalDate.now()); }

    public Medicine save(Medicine m) {
        boolean isNew = m.getId() == null;
        Medicine saved = repo.save(m);
        log.log(isNew ? "MEDICINE_ADDED" : "MEDICINE_UPDATED", "MEDICINE", saved.getName(),
            isNew ? "Added with stock=" + saved.getStockQuantity() + ", price=$" + saved.getPrice()
                  : "Updated stock=" + saved.getStockQuantity() + ", price=$" + saved.getPrice());
        if (saved.getStockQuantity() < 50) {
            log.log("STOCK_LOW", "MEDICINE", saved.getName(),
                "Stock is " + saved.getStockQuantity() + " units (below threshold of 50)");
        }
        return saved;
    }

    public void delete(Long id) {
        Medicine m = findById(id);
        repo.deleteById(id);
        log.log("MEDICINE_DELETED", "MEDICINE", m.getName(), "Medicine removed from inventory");
    }

    public long countAll() { return repo.count(); }
    public long countLowStock() { return repo.countByStockQuantityLessThan(50); }
    public long countExpiringSoon() {
        return repo.countExpiringSoon(LocalDate.now(), LocalDate.now().plusDays(30));
    }
}
