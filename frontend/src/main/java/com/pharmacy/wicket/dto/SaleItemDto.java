package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class SaleItemDto implements Serializable {
    private Long id;
    private int quantity;
    private double unitPrice;
    private double subtotal;
    private MedicineDto medicine;
}
