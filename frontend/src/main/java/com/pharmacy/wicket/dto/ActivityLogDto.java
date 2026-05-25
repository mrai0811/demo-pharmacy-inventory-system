package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class ActivityLogDto implements Serializable {
    private Long id;
    private String action;
    private String entityType;
    private String entityName;
    private String details;
    private LocalDateTime createdAt;
    public String getFormattedTime() {
        if (createdAt == null) return "—";
        return createdAt.toString().replace("T"," ").substring(0,16);
    }
    public String getActionBadgeClass() {
        if (action == null) return "badge-action-default";
        return switch (action) {
            case "SALE_PROCESSED"   -> "badge-action-sale";
            case "STOCK_LOW"        -> "badge-action-warn";
            case "MEDICINE_ADDED",
                 "SUPPLIER_ADDED",
                 "CATEGORY_ADDED"   -> "badge-action-add";
            case "MEDICINE_DELETED",
                 "SUPPLIER_DELETED",
                 "CATEGORY_DELETED" -> "badge-action-delete";
            default                 -> "badge-action-default";
        };
    }
}
