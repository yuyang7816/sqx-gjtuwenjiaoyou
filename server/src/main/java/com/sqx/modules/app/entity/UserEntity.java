package com.sqx.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;


/**
 * 用户
 */
@Data
@ApiModel("用户")
@TableName("tb_user")
public class UserEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户id")
    @TableId(type = IdType.AUTO, value = "user_id")
    private Long userId;
    /**
     * 用户名
     */
    @TableField(condition = SqlCondition.LIKE)
    @ApiModelProperty("用户名")
    private String userName;

    /**
     * 手机号
     */
    @TableField(condition = SqlCondition.LIKE)
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 生日
     */
    private String birthday;

    /**
     * 头像
     */
    @ApiModelProperty("头像")
    private String avatar;

    /**
     * 性别 1男 2女
     */
    @ApiModelProperty("性别 1男 2女")
    private Integer sex;
    /**
     * 年龄
     */
    @ApiModelProperty("年龄")
    private Integer age;

    /**
     * 微信小程序openid
     */
    @ApiModelProperty("微信小程序openid")
    @TableField("open_id")
    private String openId;

    private String dyOpenId;

    /**
     * 微信app openid
     */
    @ApiModelProperty("微信公众号openid")
    @TableField("wx_open_id")
    private String wxOpenId;

    /**
     * 密码
     */
    private String password;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private String updateTime;

    /**
     * 苹果id
     */
    @TableField("apple_id")
    private String appleId;

    /**
     * 手机类型 1安卓 2ios
     */
    @TableField("sys_phone")
    private Integer sysPhone;

    /**
     * 状态 1正常 2禁用
     */
    private Integer status;

    /**
     * 来源 app 小程序 公众号
     */
    private String platform;

    /**
     * 积分
     */
    private Integer jifen;

    /**
     * 邀请码
     */
    @TableField("invitation_code")
    private String invitationCode;

    /**
     * 邀请人邀请码
     */
    @TableField("inviter_code")
    private String inviterCode;

    /**
     * app推送
     */
    private String clientid;

    /**
     * 支付宝账号
     */
    private String zhiFuBao;

    /**
     * 支付宝昵称
     */
    private String zhiFuBaoName;

    /**
     * 是否实名认证
     */
    private Integer isAuthentication;

    /**
     * 是否接受消息推送 1是 2否
     */
    private Integer isSendMsg;

    /**
     * 微信提现图片
     */
    private String wxImg;

    /**
     * 消息
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String msg;

    /**
     * 佣金比例
     */
    private BigDecimal rate;

    /**
     * 直属佣金比例
     */
    private BigDecimal zhiRate;

    /**
     * 非直属佣金比例
     */
    private BigDecimal feiRate;
    /**
     * 代理佣金
     */
    private BigDecimal agentRate;

    /**
     * 公会id
     */
    private Long consortiaId;

    /**
     * 公会订单抽成
     */
    private BigDecimal consortiaOrdersRate;

    /**
     * 礼物抽成
     */
    private BigDecimal consortiaGiftRate;

    /**
     * 用户ip
     */
    private String userIp;

    /**
     * ip归属地
     */
    private String ipAddress;

    /**
     * 是否是风险账号
     */
    private Integer risk;

    /**
     * 年月日 最近一次登录
     */
    private String recentlyData;

    /**
     * 1在线 2下线
     */
    private Integer onLine;

    /**
     * 照片
     */
    private String photo;

    /**
     * 自我介绍
     */
    private String content;

    /**
     * 是否是会员 0否 1是
     */
    private Integer isVip;

    /**
     * 位置 省
     */
    private String province;

    /**
     * 位置 市
     */
    private String city;

    /**
     * 经度
     */
    private String longitude;

    /**
     * 纬度
     */
    private String latitude;

    /**
     * 会员结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime vipEndTime;

    /**
     * 系统用户id  如果是虚拟用户 则有这个id
     */
    private Long sysUserId;

    /**
     * 是否开启附近好友 1是 2关
     */
    private Integer isFriend;

    /**
     * 身高
     */
    private String height;

    /**
     * 体重
     */
    private String weight;

    /**
     * 社交人格
     */
    private String label;

    /**
     * 语音介绍
     */
    private String musicUrl;

    /**
     * 语音秒数
     */
    private String musicSec;

    /**
     * 是否是新用户 1否
     */
    private Integer isNewUser;

    /**
     * 背景图
     */
    private String userBackgroundImage;

    /**
     * 邮件
     */
    private String email;

    /**
     * 银行卡账号
     */
    private String recipient;

    /**
     * 银行卡号
     */
    private String bankNumber;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行地址
     */
    private String bankAddress;

    @TableField(exist = false)
    private String money;


    @TableField(exist = false)
    private Integer followCount;


    @TableField(exist = false)
    private String consortiaName;

    @TableField(exist = false)
    private String consortiaNo;

    @TableField(exist = false)
    private Integer ordersCount;

    @TableField(exist = false)
    private String activityApplyTime;

    @TableField(exist = false)
    private Integer fans;

    @TableField(exist = false)
    private Integer collect;

    @TableField(exist = false)
    private Integer attention;

    @TableField(exist = false)
    private Integer goodCount;

    @TableField(exist = false)
    private String sysUserName;

    @TableField(exist = false)
    private String talentName;
    @TableField(exist = false)
    private String talentImg;

    @TableField(exist = false)
    private String distance;

    /**
     * 验证码
     */
    @TableField(exist = false)
    private String code;


}
