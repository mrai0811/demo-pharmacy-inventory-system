package com.pharmacy.controller;
import com.pharmacy.entity.Supplier;
import com.pharmacy.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/suppliers") @CrossOrigin(origins = "http://localhost:8081")
public class SupplierController {
    private final SupplierService service;
    public SupplierController(SupplierService service) { this.service = service; }

    @GetMapping  public List<Supplier> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Supplier getOne(@PathVariable Long id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body) {
        try {
            String name = body.get("name");
            if (name == null || name.isBlank()) return ResponseEntity.badRequest().body(Map.of("error","Name is required"));
            Supplier s = new Supplier();
            s.setName(name.trim());
            s.setContactEmail(body.getOrDefault("contactEmail",""));
            s.setPhone(body.getOrDefault("phone",""));
            s.setAddress(body.getOrDefault("address",""));
            return ResponseEntity.ok(service.save(s));
        } catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            Supplier s = service.findById(id);
            if (body.containsKey("name")) s.setName(body.get("name").trim());
            if (body.containsKey("contactEmail")) s.setContactEmail(body.get("contactEmail"));
            if (body.containsKey("phone")) s.setPhone(body.get("phone"));
            if (body.containsKey("address")) s.setAddress(body.get("address"));
            return ResponseEntity.ok(service.save(s));
        } catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try { service.delete(id); return ResponseEntity.noContent().build(); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("error","Cannot delete: may be linked to medicines")); }
    }
}
