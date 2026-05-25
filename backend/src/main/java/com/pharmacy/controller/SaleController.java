package com.pharmacy.controller;

import com.pharmacy.entity.*;
import com.pharmacy.service.SaleService;
import com.pharmacy.repository.MedicineRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "http://localhost:8081")
public class SaleController {

    private final SaleService service;
    private final MedicineRepository medRepo;

    public SaleController(SaleService service, MedicineRepository medRepo) {
        this.service = service;
        this.medRepo = medRepo;
    }

    @GetMapping
    public List<Sale> getAll() { return service.getAll(); }

    @GetMapping("/recent")
    public List<Sale> getRecent() { return service.getRecent(); }

    @GetMapping("/{id}")
    public Sale getOne(@PathVariable Long id) { return service.findById(id); }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return Map.of(
            "todayRevenue", service.getTodayRevenue(),
            "todayCount",   service.getTodayCount()
        );
    }

    // Accept a plain map to avoid Jackson deserialization issues with nested entities
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        try {
            Sale sale = new Sale();
            sale.setCustomerName((String) body.getOrDefault("customerName", "Walk-in"));

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> itemMaps = (List<Map<String, Object>>) body.get("items");
            if (itemMaps == null || itemMaps.isEmpty())
                return ResponseEntity.badRequest().body(Map.of("error", "No items in sale."));

            List<SaleItem> items = new ArrayList<>();
            for (Map<String, Object> im : itemMaps) {
                Long medId = Long.parseLong(im.get("medicineId").toString());
                int  qty   = Integer.parseInt(im.get("quantity").toString());
                Medicine med = medRepo.findById(medId)
                    .orElseThrow(() -> new RuntimeException("Medicine not found: " + medId));
                SaleItem si = new SaleItem();
                si.setMedicine(med);
                si.setQuantity(qty);
                si.setSale(sale);
                items.add(si);
            }
            sale.setItems(items);
            return ResponseEntity.ok(service.processSale(sale));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
