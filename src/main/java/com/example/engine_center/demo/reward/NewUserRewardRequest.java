package com.example.engine_center.demo.reward;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 新用户奖励发放请求
 * 用于封装用户注册时的上下文数据
 */
@Data
@Builder
public class NewUserRewardRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @NotBlank(message = "用户ID不能为空")
    private String userId;

    /**
     * 是否新用户
     */
    private Boolean isNewUser;

    /**
     * 注册时间 (时间戳，毫秒)
     */
    private Long registerTime;

    /**
     * 用户等级
     */
    private String userLevel;

    /**
     * 注册渠道 (APP/WEB/MP/OTHER)
     */
    private String channel;

    /**
     * 邀请人ID
     */
    private String inviterId;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 扩展属性，可传递额外参数
     */
    private java.util.Map<String, Object> extraParams;
}
