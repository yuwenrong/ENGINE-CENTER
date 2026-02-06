package com.example.engine_center.service.metadata;

import com.example.engine_center.entity.metadata.Metadata;
import com.example.engine_center.enums.MetadataCategory;

import java.util.List;

/**
 * 元数据管理服务接口
 */
public interface MetadataService {

    /**
     * 创建元数据
     */
    Metadata createMetadata(Metadata metadata);

    /**
     * 更新元数据
     */
    Metadata updateMetadata(Long id, Metadata metadata);

    /**
     * 删除元数据
     */
    void deleteMetadata(Long id);

    /**
     * 根据ID查询元数据
     */
    Metadata getMetadataById(Long id);

    /**
     * 根据编码查询元数据
     */
    Metadata getMetadataByCode(String code);

    /**
     * 查询所有元数据
     */
    List<Metadata> listAllMetadata();

    /**
     * 根据分类查询元数据
     */
    List<Metadata> listMetadataByCategory(MetadataCategory category);

    /**
     * 根据场景编码查询元数据
     */
    List<Metadata> listMetadataBySceneCode(String sceneCode);
}
