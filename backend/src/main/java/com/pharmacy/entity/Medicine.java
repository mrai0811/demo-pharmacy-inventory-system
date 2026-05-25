package com.pharmacy.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    private String genericName;
    private String manufacturer;
    private double price;
    private int stockQuantity;
    private LocalDate expiryDate;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;
}