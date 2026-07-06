package com.neusoft.nep.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_aqi_record")
public class AqiRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private Long gridWorkerId;
    private String province;
    private String city;
    private Integer so2Level;
    private Integer coLevel;
    private Integer pm25Level;
    private Integer aqiLevel;
    private Boolean isExceed;
    private LocalDateTime createTime;
}
