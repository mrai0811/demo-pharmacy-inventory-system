package com.pharmacy.wicket.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.io.Serializable;
@Data @JsonIgnoreProperties(ignoreUnknown=true)
public class StatsDto implements Serializable {
    private long total;
    private long lowStock;
    private long expiringSoon;
}
