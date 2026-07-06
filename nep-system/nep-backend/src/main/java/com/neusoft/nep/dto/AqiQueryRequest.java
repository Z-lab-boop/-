package com.neusoft.nep.dto;
import lombok.Data;
@Data
public class AqiQueryRequest {
    private Long current = 1L;
    private Long size = 10L;
    private String province;
    private String city;
    private Boolean isExceed;
}
