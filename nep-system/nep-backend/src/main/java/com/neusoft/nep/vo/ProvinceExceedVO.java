package com.neusoft.nep.vo;
import lombok.Data;
@Data
public class ProvinceExceedVO {
    private String province;
    private Long so2ExceedCount;
    private Long coExceedCount;
    private Long pm25ExceedCount;
    private Long aqiExceedCount;
}
