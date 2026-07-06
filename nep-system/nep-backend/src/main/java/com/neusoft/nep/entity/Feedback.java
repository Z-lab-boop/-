package com.neusoft.nep.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long supervisorId;
    private String province;
    private String city;
    private String detailAddress;
    private Integer estimateAqiLevel;
    private String airDesc;
    private Integer status;
    private Long gridWorkerId;
    private LocalDateTime assignTime;
    private LocalDateTime createTime;
}
