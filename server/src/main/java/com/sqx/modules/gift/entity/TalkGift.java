package com.sqx.modules.gift.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * (TalkGift)实体类
 *
 * @author makejava
 * @since 2024-04-10 15:18:59
 */
@Data
public class TalkGift implements Serializable {
    private static final long serialVersionUID = -30855070915083049L;

    @TableId(type = IdType.AUTO)
    private Integer id;
/**
     * 动态id
     */
    private Integer talkId;
/**
     * 动态所属用户ID
     */
    private Long userId;
/**
     * 礼物赠送者ID
     */
    private Long sendUserId;
/**
     * 礼物id
礼物ID
     */
    private Integer giftId;
/**
     * 礼物名称
     */
    private String giftName;
/**
     * 礼物图片
     */
    private String giftImg;
/**
     * 礼物金额
     */
    private BigDecimal giftMoney;
/**
     * 用户所得金额
     */
    private BigDecimal userMoney;
/**
     * 平台抽成所得
     */
    private BigDecimal platformMoney;
/**
     * 抽成费率(0.1为10%)
     */
    private BigDecimal propRate;
/**
     * 创建时间
     */
    private LocalDateTime createTime;

    private Integer popularValue;

    @TableField(exist = false)
        private Integer giftNum;


}

