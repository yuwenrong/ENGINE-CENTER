package com.example.engine_center.repository;

import com.example.engine_center.entity.metadata.Metadata;
import com.example.engine_center.enums.MetadataCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataRepository extends JpaRepository<Metadata, Long> {

    Optional<Metadata> findByCodeAndDeletedFalse(String code);

    List<Metadata> findByCategoryAndDeletedFalse(MetadataCategory category);

    List<Metadata> findBySceneCodeAndDeletedFalse(String sceneCode);

    List<Metadata> findByDeletedFalse();
}
