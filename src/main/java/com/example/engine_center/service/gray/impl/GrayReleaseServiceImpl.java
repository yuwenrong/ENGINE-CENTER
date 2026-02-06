package com.example.engine_center.service.gray.impl;

import com.example.engine_center.entity.gray.GrayRelease;
import com.example.engine_center.entity.gray.GrayReleaseCondition;
import com.example.engine_center.enums.GrayDimension;
import com.example.engine_center.enums.GrayStatus;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.GrayReleaseRepository;
import com.example.engine_center.service.gray.GrayReleaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GrayReleaseServiceImpl implements GrayReleaseService {

    private final GrayReleaseRepository grayReleaseRepository;

    @Override
    @Transactional
    public GrayRelease createGrayRelease(GrayRelease grayRelease) {
        grayRelease.setStatus(GrayStatus.PENDING);
        grayRelease.setFullReleased(false);
        return grayReleaseRepository.save(grayRelease);
    }

    @Override
    @Transactional
    public GrayRelease updateGrayRelease(Long id, GrayRelease grayRelease) {
        GrayRelease existing = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        if (existing.getStatus() != GrayStatus.PENDING) {
            throw new BusinessException("只能修改待灰度状态的灰度发布");
        }
        
        existing.setGrayName(grayRelease.getGrayName());
        existing.setPercentage(grayRelease.getPercentage());
        existing.setStartTime(grayRelease.getStartTime());
        existing.setEndTime(grayRelease.getEndTime());
        
        return grayReleaseRepository.save(existing);
    }

    @Override
    @Transactional
    public void startGray(Long id) {
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        gray.setStatus(GrayStatus.RUNNING);
        gray.setStartTime(LocalDateTime.now());
        grayReleaseRepository.save(gray);
    }

    @Override
    @Transactional
    public void pauseGray(Long id) {
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        if (gray.getStatus() != GrayStatus.RUNNING) {
            throw new BusinessException("只能暂停运行中的灰度发布");
        }
        
        gray.setStatus(GrayStatus.PAUSED);
        grayReleaseRepository.save(gray);
    }

    @Override
    @Transactional
    public void resumeGray(Long id) {
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        if (gray.getStatus() != GrayStatus.PAUSED) {
            throw new BusinessException("只能继续已暂停的灰度发布");
        }
        
        gray.setStatus(GrayStatus.RUNNING);
        grayReleaseRepository.save(gray);
    }

    @Override
    @Transactional
    public void fullRelease(Long id, String operator) {
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        gray.setStatus(GrayStatus.FULL_RELEASE);
        gray.setFullReleased(true);
        gray.setFullReleasedAt(LocalDateTime.now());
        gray.setFullReleasedBy(operator);
        gray.setPercentage(100);
        grayReleaseRepository.save(gray);
    }

    @Override
    @Transactional
    public void terminateGray(Long id) {
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        gray.setStatus(GrayStatus.TERMINATED);
        grayReleaseRepository.save(gray);
    }

    @Override
    public List<GrayRelease> listGrayReleasesByRuleId(Long ruleId) {
        return grayReleaseRepository.findByRuleIdAndDeletedFalse(ruleId);
    }

    @Override
    public List<GrayRelease> listGrayReleasesByStatus(GrayStatus status) {
        return grayReleaseRepository.findByStatusAndDeletedFalse(status);
    }

    @Override
    @Transactional
    public void adjustPercentage(Long id, Integer percentage) {
        if (percentage < 0 || percentage > 100) {
            throw new BusinessException("灰度比例必须在0-100之间");
        }
        
        GrayRelease gray = grayReleaseRepository.findById(id)
                .orElseThrow(() -> new BusinessException("灰度发布不存在"));
        
        if (gray.getStatus() != GrayStatus.RUNNING && gray.getStatus() != GrayStatus.PAUSED) {
            throw new BusinessException("只能调整运行中或暂停状态的灰度比例");
        }
        
        gray.setPercentage(percentage);
        grayReleaseRepository.save(gray);
    }

    @Override
    public boolean isGrayHit(Long grayReleaseId, String userId, String deviceType) {
        GrayRelease gray = grayReleaseRepository.findById(grayReleaseId)
                .orElse(null);
        
        if (gray == null || gray.getStatus() != GrayStatus.RUNNING) {
            return false;
        }
        
        // 检查时间范围
        LocalDateTime now = LocalDateTime.now();
        if (gray.getStartTime() != null && now.isBefore(gray.getStartTime())) {
            return false;
        }
        if (gray.getEndTime() != null && now.isAfter(gray.getEndTime())) {
            return false;
        }
        
        // 检查灰度条件
        List<GrayReleaseCondition> conditions = gray.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            // 按百分比灰度
            return isPercentageHit(userId, gray.getPercentage());
        }
        
        for (GrayReleaseCondition condition : conditions) {
            if (!checkCondition(condition, userId, deviceType)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean isPercentageHit(String userId, Integer percentage) {
        if (percentage == null || percentage <= 0) {
            return false;
        }
        if (percentage >= 100) {
            return true;
        }
        // 基于用户ID计算哈希值判断是否命中
        int hash = Math.abs(userId.hashCode());
        return hash % 100 < percentage;
    }
    
    private boolean checkCondition(GrayReleaseCondition condition, String userId, String deviceType) {
        GrayDimension dimension = condition.getDimension();
        String value = condition.getDimensionValue();
        
        switch (dimension) {
            case USER_ID:
                return userId.equals(value);
            case DEVICE_TYPE:
                return deviceType.equals(value);
            case TRAFFIC_PERCENTAGE:
                return isPercentageHit(userId, Integer.parseInt(value));
            default:
                return false;
        }
    }
}
