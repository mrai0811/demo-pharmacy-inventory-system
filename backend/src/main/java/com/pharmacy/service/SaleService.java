package com.pharmacy.service;
import com.pharmacy.entity.*;
import com.pharmacy.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service @Transactional
public class SaleService {
    private final SaleRepository saleRepo;
    private final MedicineRepository medRepo;
    private final ActivityLogService log;

    public SaleService(SaleRepository saleRepo, MedicineRepository medRepo, ActivityLogService log) {
        this.saleRepo = saleRepo; this.medRepo = medRepo; this.log = log;
    }

    public Sale processSale(Sale sale) {
        double total = 0;
        StringBuilder detail = new StringBuilder("Items: ");
        for (SaleItem item : sale.getItems()) {
            Medicine med = medRepo.findById(item.getMedicine().getId())
                .orElseThrow(() -> new RuntimeException("Medicine not found"));
            if (med.getStockQuantity() < item.getQuantity())
                throw new IllegalStateException("Insufficient stock for: " + med.getName()
                    + " (available: " + med.getStockQuantity() + ")");
            med.setStockQuantity(med.getStockQuantity() - item.getQuantity());
            medRepo.save(med);
            item.setUnitPrice(med.getPrice());
            item.setSubtotal(med.getPrice() * item.getQuantity());
            item.setSale(sale);
            total += item.getSubtotal();
            detail.append(med.getName()).append(" x").append(item.getQuantity()).append(", ");
            if (med.getStockQuantity() < 50)
                log.log("STOCK_LOW", "MEDICINE", med.getName(),
                    "Stock dropped to " + med.getStockQuantity() + " after sale");
        }
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotalAmount(total);
        Sale saved = saleRepo.save(sale);
        log.log("SALE_PROCESSED", "SALE", "Sale #" + saved.getId(),
            "Customer: " + (sale.getCustomerName() != null ? sale.getCustomerName() : "Walk-in")
            + " | Total: $" + String.format("%.2f", total) + " | " + detail);
        return saved;
    }

    public List<Sale> getAll() { return saleRepo.findAll(); }
    public List<Sale> getRecent() { return saleRepo.findTop10ByOrderBySaleDateDesc(); }
    public Sale findById(Long id) { return saleRepo.findById(id).orElseThrow(); }

    public double getTodayRevenue() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime end   = start.plusDays(1).minusSeconds(1);
        return saleRepo.sumRevenueBetween(start, end);
    }

    public long getTodayCount() {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime end   = start.plusDays(1).minusSeconds(1);
        return saleRepo.countBetween(start, end);
    }
}
