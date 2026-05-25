package com.pharmacy.wicket.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

@Data
public class PaymentRequest implements Serializable {
    private String customerName;
    private List<SaleItemDto> cartItems;
    private double total;

    public PaymentRequest(String customerName, List<SaleItemDto> cartItems) {
        this.customerName = customerName;
        this.cartItems    = cartItems;
        this.total        = cartItems.stream().mapToDouble(SaleItemDto::getSubtotal).sum();
    }
}
