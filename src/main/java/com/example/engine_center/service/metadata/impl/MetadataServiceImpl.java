package com.example.engine_center.service.metadata.impl;

import com.example.engine_center.entity.metadata.Metadata;
import com.example.engine_center.enums.MetadataCategory;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.MetadataRepository;
import com.example.engine_center.service.metadata.MetadataService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MetadataServiceImpl implements MetadataService {

    private final MetadataRepository metadataRepository;

    @Override
    @Transactional
    public Metadata createMetadata(Metadata metadata) {
        if (metadataRepository.findByCodeAndDeletedFalse(metadata.getCode()).isPresent()) {
            throw new BusinessException("元数据编码已存在");
        }
        return metadataRepository.save(metadata);
    }

    @Override
    @Transactional
    @CacheEvict(value = "metadata", key = "#id")
    public Metadata updateMetadata(Long id, Metadata metadata) {
        Metadata existing = metadataRepository.findById(id)
                .orElseThrow(() -> new BusinessException("元数据不存在"));
        
        existing.setName(metadata.getName());
        existing.setDescription(metadata.getDescription());
        existing.setCategory(metadata.getCategory());
        existing.setDataType(metadata.getDataType());
        existing.setDefaultValue(metadata.getDefaultValue());
        existing.setValidationRule(metadata.getValidationRule());
        existing.setRequired(metadata.getRequired());
        
        return metadataRepository.save(existing);
    }

    @Override
    @Transactional
    @CacheEvict(value = "metadata", key = "#id")
    public void deleteMetadata(Long id) {
        Metadata metadata = metadataRepository.findById(id)
                .orElseThrow(() -> new BusinessException("元数据不存在"));
        metadata.setDeleted(true);
        metadataRepository.save(metadata);
    }

    @Override
    @Cacheable(value = "metadata", key = "#id")
    public Metadata getMetadataById(Long id) {
        return metadataRepository.findById(id)
                .filter(m -> !m.getDeleted())
                .orElseThrow(() -> new BusinessException("元数据不存在"));
    }

    @Override
    @Cacheable(value = "metadata", key = "#code")
    public Metadata getMetadataByCode(String code) {
        return metadataRepository.findByCodeAndDeletedFalse(code)
                .orElseThrow(() -> new BusinessException("元数据不存在"));
    }

    @Override
    public List<Metadata> listAllMetadata() {
        return metadataRepository.findByDeletedFalse();
    }

    @Override
    public List<Metadata> listMetadataByCategory(MetadataCategory category) {
        return metadataRepository.findByCategoryAndDeletedFalse(category);
    }

    @Override
    public List<Metadata> listMetadataBySceneCode(String sceneCode) {
        return metadataRepository.findBySceneCodeAndDeletedFalse(sceneCode);
    }
}
