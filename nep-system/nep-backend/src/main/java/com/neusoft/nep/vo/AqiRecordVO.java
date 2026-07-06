package com.neusoft.nep.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AqiRecordVO {
    private Long id;
    private Long feedbackId;
    private Long gridWorkerId;
    private String gridWorkerName;
    private String province;
    private String city;
    private String detailAddress;
    private Integer so2Level;
    private Integer coLevel;
    private Integer pm25Level;
    private Integer aqiLevel;
    private Boolean isExceed;
    private LocalDateTime createTime;
}
