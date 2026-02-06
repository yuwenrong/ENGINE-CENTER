package com.example.engine_center.repository;

import com.example.engine_center.entity.version.RuleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleVersionRepository extends JpaRepository<RuleVersion, Long> {

    List<RuleVersion> findByRuleIdOrderByVersionNumberDesc(Long ruleId);

    Optional<RuleVersion> findByRuleIdAndVersionNumber(Long ruleId, Integer versionNumber);

    Optional<RuleVersion> findTopByRuleIdOrderByVersionNumberDesc(Long ruleId);
}
