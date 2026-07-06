package com.neusoft.nep.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackVO {
    private Long id;
    private Long supervisorId;
    private String supervisorName;
    private String supervisorPhone;
    private String province;
    private String city;
    private String detailAddress;
    private Integer estimateAqiLevel;
    private String airDesc;
    private Integer status;
    private Long gridWorkerId;
    private String gridWorkerName;
    private LocalDateTime assignTime;
    private LocalDateTime createTime;
}
