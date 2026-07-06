package com.neusoft.nep.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.nep.entity.AqiRecord;
import com.neusoft.nep.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AqiRecordMapper extends BaseMapper<AqiRecord> {
    IPage<AqiRecordVO> selectAqiPage(Page<?> page, @Param("province") String province, @Param("city") String city, @Param("isExceed") Boolean isExceed);
    AqiRecordVO selectAqiDetail(@Param("id") Long id);
    List<ProvinceExceedVO> selectProvinceExceed();
    List<AqiDistributionVO> selectAqiDistribution();
    List<AqiTrendVO> selectAqiTrend();
}
