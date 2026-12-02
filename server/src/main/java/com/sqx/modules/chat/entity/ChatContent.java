package com.sqx.modules.chat.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 聊天内容对象 chat_content
 * 
 * @author fang
 * @date 2020-03-17
 */
@Data
@TableName("chat_content")
public class ChatContent {
    private static final long serialVersionUID = 1L;

    /** 聊天内容id */
    @TableId(type = IdType.AUTO)
    private Long chatContentId;

    /** 聊天会话id */
    private Long chatConversationId;

    /** 聊天内容 */
    private String content;

    private String byContent;

    /** 聊天类型 类型 1文字 2图片 3语音 4表情包  5视频通话 6语音通话 7礼物 8微信 9消息通知*/
    private String messageType;

    /**
     * 微信状态 1申请中 2通过 3拒绝 4回复微信
     */
    private Integer wxStatus;

    /**
     * 通话状态 1申请中 2通话中 3已取消 4已拒绝  5已结束
     */
    private Integer videoStatus;

    /**
     * 语音聊天收费 价格
     */
    private BigDecimal voiceChatPrice;

    /**
     * 视频聊天收费 价格
     */
    private BigDecimal videoChatPrice;

    private BigDecimal payMoney;

    /** 宽度 */
    private String width;

    /** 高度 */
    private String height;

    /**
     * 通话时长
     */
    private String voiceLength;

    /**
     * 扣费次数 校验字段
     */
    private Integer priceCount;

    /** 发送人 */
    private Long userId;

    private Long byUserId;

    /** 状态（0未读 1已读） */
    private Integer status;
    /**
     * 创建时间
     */
    private String createTime;
    /**
     * 删除标识 1删除
     */
    private Integer isDelete;

}
