package com.example.engine_center.service.gray;

import com.example.engine_center.entity.gray.GrayRelease;
import com.example.engine_center.enums.GrayStatus;

import java.util.List;

/**
 * 灰度发布服务接口
 */
public interface GrayReleaseService {

    /**
     * 创建灰度发布
     */
    GrayRelease createGrayRelease(GrayRelease grayRelease);

    /**
     * 更新灰度发布
     */
    GrayRelease updateGrayRelease(Long id, GrayRelease grayRelease);

    /**
     * 开始灰度
     */
    void startGray(Long id);

    /**
     * 暂停灰度
     */
    void pauseGray(Long id);

    /**
     * 继续灰度
     */
    void resumeGray(Long id);

    /**
     * 全量发布
     */
    void fullRelease(Long id, String operator);

    /**
     * 终止灰度
     */
    void terminateGray(Long id);

    /**
     * 根据规则ID查询灰度发布
     */
    List<GrayRelease> listGrayReleasesByRuleId(Long ruleId);

    /**
     * 根据状态查询灰度发布
     */
    List<GrayRelease> listGrayReleasesByStatus(GrayStatus status);

    /**
     * 调整灰度比例
     */
    void adjustPercentage(Long id, Integer percentage);

    /**
     * 检查是否命中灰度
     */
    boolean isGrayHit(Long grayReleaseId, String userId, String deviceType);
}
