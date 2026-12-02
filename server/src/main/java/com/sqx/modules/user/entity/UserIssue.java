package com.sqx.modules.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.sqx.modules.app.entity.UserEntity;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description user_issue
 * @author fang
 * @date 2024-08-23
 */
@Data
public class UserIssue implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    /**
     * 个人资料信息id
     */
    private Long userIssueId;

    /**
     * 用户id
     */
    private Long userId;

    @TableField(exist = false)
    private UserEntity user;

    /**
     * 个人形象展示
     */
    private String userImages;

    /**
     * 昵称
     */
    private String userName;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 生日
     */
    private String birthday;

    /**
     * 身高
     */
    private String height;

    /**
     * 体重
     */
    private String weight;

    /**
     * 学历
     */
    private String qualification;

    /**
     * 职业
     */
    private String occupation;

    /**
     * 公司
     */
    private String corporation;

    /**
     * 家乡 省
     */
    private String homeTownProvince;

    /**
     * 家乡 市
     */
    private String homeTownCity;

    /**
     * 家乡 区
     */
    private String homeTownDistricts;

    /**
     * 所在地 省
     */
    private String addressProvince;

    /**
     * 所在地 市
     */
    private String addressCity;

    /**
     * 所在地 区
     */
    private String addressDistricts;

    /**
     * 月收入
     */
    private String monthlyIncome;

    /**
     * 婚姻状况
     */
    private String maritalStatus;

    /**
     * 有无房产
     */
    private String isHouse;

    /**
     * 购车情况
     */
    private String isCar;

    /**
     * 是否开启语音聊天 1是
     */
    private Integer isVoiceChat;

    /**
     * 是否开启视频聊天 1是
     */
    private Integer isVideoChat;

    /**
     * 语音聊天收费 价格
     */
    private BigDecimal voiceChatPrice;

    /**
     * 视频聊天收费 价格
     */
    private BigDecimal videoChatPrice;
    
    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 状态 1审核中 2已通过 3已拒绝
     */
    private Integer status;

    /**
     * 经度
     */
    private String longitude;

    /**
     * 纬度
     */
    private String latitude;

    /**
     * 是否推荐 1是
     */
    private Integer isRecommend;

    /**
     * 是否高颜值 1是
     */
    private Integer isBeautiful;

    /**
     * 是否特惠 1是
     */
    private Integer isPreference;

    /**
     * 兴趣爱好
     */
    private String hobbiesInterests;

    /**
     * 自我介绍
     */
    private String introduceYourself;

    /**
     * 拒绝理由
     */
    private String auditContent;

    @TableField(exist = false)
    private String nickName;

    @TableField(exist = false)
    private String phone;

    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private String city;

    @TableField(exist = false)
    private Integer counts;

    @TableField(exist = false)
    private Integer age;

    @TableField(exist = false)
    private String distance;

    /**
     * 1在线 2下线
     */
    @TableField(exist = false)
    private Integer onLine;

    @TableField(exist = false)
    private Integer userFollowCount;

    @TableField(exist = false)
    private Integer isAuthentication;

    public UserIssue() {}
}
