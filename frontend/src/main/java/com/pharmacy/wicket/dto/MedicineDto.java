package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class MedicineDto implements Serializable {
    private Long id;
    private String name;
    private String genericName;
    private String manufacturer;
    private double price;
    private int stockQuantity;
    private LocalDate expiryDate;
    private CategoryDto category;
    private SupplierDto supplier;
    public String getCategoryName() { return category != null ? category.getName() : "—"; }
    public String getSupplierName()  { return supplier  != null ? supplier.getName()  : "—"; }
    public String getStockBadge() {
        if (stockQuantity < 20) return "badge-critical";
        if (stockQuantity < 50) return "badge-low";
        return "badge-ok";
    }
    public boolean isExpiringSoon() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now().plusDays(30));
    }
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }
}
