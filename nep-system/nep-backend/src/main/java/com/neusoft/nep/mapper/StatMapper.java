package com.neusoft.nep.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StatMapper {
    @Select("select count(*) from t_aqi_record")
    Long totalAqiCount();
    @Select("select count(*) from t_aqi_record where is_exceed = 0")
    Long goodAqiCount();
    @Select("select count(*) from t_aqi_record where is_exceed = 1")
    Long exceedAqiCount();
    @Select("select count(distinct province) from t_region")
    Long totalProvinceCount();
    @Select("select count(distinct province) from t_aqi_record")
    Long usedProvinceCount();
    @Select("select count(*) from t_region")
    Long totalCityCount();
    @Select("select count(distinct concat(province, '|', city)) from t_aqi_record")
    Long usedCityCount();
}
