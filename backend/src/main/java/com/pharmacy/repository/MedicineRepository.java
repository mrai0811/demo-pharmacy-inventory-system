package com.pharmacy.repository;
import com.pharmacy.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByNameContainingIgnoreCase(String name);
    List<Medicine> findByStockQuantityLessThan(int threshold);
    List<Medicine> findByExpiryDateBefore(LocalDate date);
    List<Medicine> findByCategoryId(Long categoryId);
    List<Medicine> findBySupplierId(Long supplierId);
    @Query("SELECT m FROM Medicine m WHERE m.expiryDate BETWEEN :today AND :future")
    List<Medicine> findExpiringSoon(@Param("today") LocalDate today, @Param("future") LocalDate future);
    long countByStockQuantityLessThan(int threshold);
    @Query("SELECT COUNT(m) FROM Medicine m WHERE m.expiryDate BETWEEN :today AND :future")
    long countExpiringSoon(@Param("today") LocalDate today, @Param("future") LocalDate future);
}
