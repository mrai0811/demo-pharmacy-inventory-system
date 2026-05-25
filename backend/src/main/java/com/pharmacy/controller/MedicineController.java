package com.pharmacy.controller;
import com.pharmacy.entity.*;
import com.pharmacy.repository.*;
import com.pharmacy.service.MedicineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;
@RestController @RequestMapping("/api/medicines") @CrossOrigin(origins = "http://localhost:8081")
public class MedicineController {
    private final MedicineService service;
    private final CategoryRepository catRepo;
    private final SupplierRepository supRepo;
    public MedicineController(MedicineService service, CategoryRepository catRepo, SupplierRepository supRepo) {
        this.service = service; this.catRepo = catRepo; this.supRepo = supRepo;
    }
    @GetMapping public List<Medicine> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Medicine getOne(@PathVariable Long id) { return service.findById(id); }
    @GetMapping("/search") public List<Medicine> search(@RequestParam String name) { return service.search(name); }
    @GetMapping("/low-stock") public List<Medicine> lowStock(@RequestParam(defaultValue="50") int threshold) { return service.getLowStock(threshold); }
    @GetMapping("/expiring-soon") public List<Medicine> expiringSoon() { return service.getExpiringSoon(); }
    @GetMapping("/expired") public List<Medicine> expired() { return service.getExpired(); }
    @GetMapping("/stats") public Map<String,Object> stats() {
        return Map.of("total", service.countAll(), "lowStock", service.countLowStock(), "expiringSoon", service.countExpiringSoon());
    }
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try { return ResponseEntity.ok(service.save(buildMedicine(null, body))); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try { return ResponseEntity.ok(service.save(buildMedicine(id, body))); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try { service.delete(id); return ResponseEntity.noContent().build(); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    private Medicine buildMedicine(Long id, Map<String, Object> b) {
        Medicine m = id != null ? service.findById(id) : new Medicine();
        if (b.containsKey("name")) m.setName(b.get("name").toString().trim());
        if (b.containsKey("genericName")) m.setGenericName(b.get("genericName").toString());
        if (b.containsKey("manufacturer")) m.setManufacturer(b.get("manufacturer").toString());
        if (b.containsKey("price")) m.setPrice(Double.parseDouble(b.get("price").toString()));
        if (b.containsKey("stockQuantity")) m.setStockQuantity(Integer.parseInt(b.get("stockQuantity").toString()));
        if (b.containsKey("expiryDate") && b.get("expiryDate") != null)
            m.setExpiryDate(LocalDate.parse(b.get("expiryDate").toString()));
        if (b.containsKey("categoryId") && b.get("categoryId") != null)
            m.setCategory(catRepo.findById(Long.parseLong(b.get("categoryId").toString())).orElse(null));
        if (b.containsKey("supplierId") && b.get("supplierId") != null)
            m.setSupplier(supRepo.findById(Long.parseLong(b.get("supplierId").toString())).orElse(null));
        return m;
    }
}
