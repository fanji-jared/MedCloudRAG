package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.OperationLogBean;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogBean> {

    @Select("SELECT * FROM operationlog WHERE user_id = #{userId} ORDER BY time DESC")
    List<OperationLogBean> selectByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM operationlog WHERE operation = #{operation} ORDER BY time DESC")
    List<OperationLogBean> selectByOperation(@Param("operation") String operation);

    @Select("SELECT * FROM operationlog WHERE time BETWEEN #{startTime} AND #{endTime} ORDER BY time DESC")
    List<OperationLogBean> selectByTimeRange(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
