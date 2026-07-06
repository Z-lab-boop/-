package com.neusoft.nep.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
@Data
public class FeedbackSubmitRequest {
    @NotNull(message = "监督员ID不能为空")
    private Long supervisorId;
    @NotBlank(message = "省份不能为空")
    private String province;
    @NotBlank(message = "城市不能为空")
    private String city;
    @NotBlank(message = "具体地址不能为空")
    private String detailAddress;
    @NotNull(message = "预估AQI等级不能为空")
    private Integer estimateAqiLevel;
    private String airDesc;
}
