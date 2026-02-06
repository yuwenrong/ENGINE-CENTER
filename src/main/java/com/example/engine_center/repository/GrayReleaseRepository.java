package com.example.engine_center.repository;

import com.example.engine_center.entity.gray.GrayRelease;
import com.example.engine_center.enums.GrayStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GrayReleaseRepository extends JpaRepository<GrayRelease, Long> {

    List<GrayRelease> findByRuleIdAndDeletedFalse(Long ruleId);

    List<GrayRelease> findByStatusAndDeletedFalse(GrayStatus status);

    Optional<GrayRelease> findByGrayCodeAndDeletedFalse(String grayCode);
}
