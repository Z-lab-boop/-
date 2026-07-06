package com.neusoft.nep.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class RealtimeStatVO {
    private Long totalCount;
    private Long goodCount;
    private Long exceedCount;
}
