package com.qiwenshare.file.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.qiwenshare.file.domain.ModelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ModelConfigMapper extends BaseMapper<ModelConfig> {

    @Select("SELECT * FROM model_config WHERE model_type = #{modelType}")
    List<ModelConfig> selectByModelType(@Param("modelType") String modelType);

    @Select("SELECT * FROM model_config WHERE model_type = #{modelType} AND is_default = 1")
    ModelConfig selectDefaultByModelType(@Param("modelType") String modelType);

    @Select("SELECT * FROM model_config WHERE provider = #{provider}")
    List<ModelConfig> selectByProvider(@Param("provider") String provider);

    @Update("UPDATE model_config SET is_default = 0 WHERE model_type = #{modelType}")
    int clearDefaultByModelType(@Param("modelType") String modelType);
}
