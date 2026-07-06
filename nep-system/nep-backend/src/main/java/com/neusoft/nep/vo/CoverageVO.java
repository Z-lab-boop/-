package com.neusoft.nep.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
@Data
@AllArgsConstructor
public class CoverageVO {
    private Long usedProvinceCount;
    private Long totalProvinceCount;
    private BigDecimal provinceCoverageRate;
    private Long usedCityCount;
    private Long totalCityCount;
    private BigDecimal cityCoverageRate;
}
