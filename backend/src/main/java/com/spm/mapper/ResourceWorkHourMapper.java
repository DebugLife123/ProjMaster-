package com.spm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.spm.entity.ResourceWorkHour;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

@Mapper
public interface ResourceWorkHourMapper extends BaseMapper<ResourceWorkHour> {

    List<Map<String, Object>> selectByProjectAndUser(@Param("projectId") Long projectId,
                                                     @Param("userId") Long userId,
                                                     @Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    List<Map<String, Object>> selectMonthlyReport(@Param("projectId") Long projectId,
                                                  @Param("year") Integer year,
                                                  @Param("startDate") String startDate,
                                                  @Param("endDate") String endDate);

    List<Map<String, Object>> selectWorkHourList(@Param("projectId") Long projectId,
                                                  @Param("userId") Long userId);

    List<Map<String, Object>> selectSumByTaskIds(@Param("list") List<Long> taskIds);
}
