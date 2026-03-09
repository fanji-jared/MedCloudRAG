package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.StorageQuota;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface StorageQuotaMapper extends BaseMapper<StorageQuota> {

    @Select("SELECT * FROM storage_quota WHERE user_id = #{userId}")
    StorageQuota selectByUserId(@Param("userId") Long userId);

    @Update("UPDATE storage_quota SET used_quota = used_quota + #{delta} WHERE user_id = #{userId}")
    int updateUsedQuota(@Param("userId") Long userId, @Param("delta") long delta);
}
