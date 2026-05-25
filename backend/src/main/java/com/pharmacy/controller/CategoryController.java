package com.pharmacy.controller;

import com.pharmacy.entity.Category;
import com.pharmacy.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:8081")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<Category> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Category getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> body) {
        try {
            String name = body.get("name");
            if (name == null || name.isBlank())
                return ResponseEntity.badRequest().body(Map.of("error", "Category name is required."));

            if (service.existsByName(name.trim()))
                return ResponseEntity.badRequest().body(Map.of("error", "Category \"" + name.trim() + "\" already exists."));

            Category c = new Category();
            c.setName(name.trim());
            c.setDescription(body.getOrDefault("description", "").trim());
            // Do NOT set ID — let Hibernate generate it
            return ResponseEntity.ok(service.save(c));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            Category c = service.findById(id);
            if (body.containsKey("name") && !body.get("name").isBlank())
                c.setName(body.get("name").trim());
            if (body.containsKey("description"))
                c.setDescription(body.get("description").trim());
            return ResponseEntity.ok(service.save(c));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            service.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Cannot delete — category may be linked to medicines."));
        }
    }
}
