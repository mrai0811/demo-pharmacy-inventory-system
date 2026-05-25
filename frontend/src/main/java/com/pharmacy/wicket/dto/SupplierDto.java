package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class SupplierDto implements Serializable {
    private Long id;
    private String name;
    private String contactEmail;
    private String phone;
    private String address;
}
