package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qiwenshare.file.domain.ModelConfig;
import com.qiwenshare.file.mapper.ModelConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ModelConfigService extends ServiceImpl<ModelConfigMapper, ModelConfig> {

    @Resource
    private ModelConfigMapper modelConfigMapper;

    public List<ModelConfig> listByModelType(String modelType) {
        return modelConfigMapper.selectByModelType(modelType);
    }

    public ModelConfig getDefaultByModelType(String modelType) {
        return modelConfigMapper.selectDefaultByModelType(modelType);
    }

    public List<ModelConfig> listByProvider(String provider) {
        return modelConfigMapper.selectByProvider(provider);
    }

    public void setDefault(String configId, String modelType) {
        modelConfigMapper.clearDefaultByModelType(modelType);
        
        ModelConfig config = getById(configId);
        if (config != null) {
            config.setIsDefault(true);
            updateById(config);
        }
    }
}
