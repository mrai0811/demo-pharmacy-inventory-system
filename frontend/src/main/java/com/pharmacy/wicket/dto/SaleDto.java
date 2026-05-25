package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class SaleDto implements Serializable {
    private Long id;
    private LocalDateTime saleDate;
    private String customerName;
    private double totalAmount;
    private List<SaleItemDto> items;
}
