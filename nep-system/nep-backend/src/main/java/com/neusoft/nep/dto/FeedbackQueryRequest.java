package com.neusoft.nep.dto;
import lombok.Data;
@Data
public class FeedbackQueryRequest {
    private Long current = 1L;
    private Long size = 10L;
    private String province;
    private String city;
    private Integer status;
}
