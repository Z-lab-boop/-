package com.neusoft.nep.dto;
import lombok.Data;
import javax.validation.constraints.NotNull;
@Data
public class AqiSubmitRequest {
    @NotNull(message = "反馈ID不能为空")
    private Long feedbackId;
    @NotNull(message = "网格员ID不能为空")
    private Long gridWorkerId;
    @NotNull(message = "SO2等级不能为空")
    private Integer so2Level;
    @NotNull(message = "CO等级不能为空")
    private Integer coLevel;
    @NotNull(message = "PM2.5等级不能为空")
    private Integer pm25Level;
}
