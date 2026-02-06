package com.example.engine_center.repository;

import com.example.engine_center.entity.template.RuleTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleTemplateRepository extends JpaRepository<RuleTemplate, Long> {

    Optional<RuleTemplate> findByCodeAndDeletedFalse(String code);

    List<RuleTemplate> findBySceneCodeAndDeletedFalse(String sceneCode);

    List<RuleTemplate> findByStatusAndDeletedFalse(Boolean status);

    List<RuleTemplate> findByDeletedFalse();
}
