package com.neusoft.nep.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neusoft.nep.entity.Feedback;
import com.neusoft.nep.vo.FeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {
    IPage<FeedbackVO> selectFeedbackPage(Page<?> page, @Param("province") String province, @Param("city") String city, @Param("status") Integer status);
    FeedbackVO selectFeedbackDetail(@Param("id") Long id);
    List<FeedbackVO> selectMyFeedback(@Param("supervisorId") Long supervisorId);
    List<FeedbackVO> selectWorkerTasks(@Param("gridWorkerId") Long gridWorkerId);
}
