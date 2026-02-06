package com.example.engine_center.repository;

import com.example.engine_center.entity.rule.Rule;
import com.example.engine_center.enums.RuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleRepository extends JpaRepository<Rule, Long>, JpaSpecificationExecutor<Rule> {

    Optional<Rule> findByCodeAndDeletedFalse(String code);

    List<Rule> findBySceneCodeAndStatusAndDeletedFalse(String sceneCode, RuleStatus status);

    List<Rule> findByStatusAndDeletedFalse(RuleStatus status);

    List<Rule> findByDeletedFalse();

    boolean existsByCodeAndDeletedFalse(String code);
}
