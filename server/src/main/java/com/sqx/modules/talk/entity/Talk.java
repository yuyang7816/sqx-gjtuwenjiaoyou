package com.sqx.modules.talk.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @description talk
 * @author fang
 * @date 2021-08-16
 */
@Entity
@Data
@DynamicInsert
@DynamicUpdate
public class Talk implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 动态id
     */
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long talkId;

    private Long gambitId;

    /**
     * 用户id
     */
    @Column
    private Long userId;

    /**
     * 内容
     */
    @Column
    private String content;

    /**
     * 图片
     */
    @Column
    private String img;

    /**
     * 视频地址
     */
    @Column
    private String videoUrl;

    /**
     * 状态 1待审核 2已发布 3已下架 4大发布，定时任务自动发布
     */
    @Column
    private Integer status;

    /**
     * 删除标识
     */
    @Column
    private Integer isDelete;

    /**
     * 创建时间
     */
    @Column
    private String createTime;

    /**
     * 分享次数
     */
    @Column
    private Integer shareNum;

    /**
     * 审核内容
     */
    @Column
    private String auditContent;

    /**
     * 关联活动id
     */
    @Column
    private Long activityId;

    /**
     * 城市
     */
    @Column
    private String city;

    /**
     * 详细地址
     */
    @Column
    private String address;

    /**
     * 经度
     */
    @Column
    private String longitude;

    /**
     * 纬度
     */
    @Column
    private String latitude;

    @Column
    private String province;

    @Column
    private String district;

    @Column
    private Integer goodNum;

    @Column
    private Integer adminBrowseCount;

    @Column
    private Integer isRecommend;
    /*
    * 动态人气值
    * */
    @Column
    private Integer popularValue;
    /*
     * 虚拟浏览次数
     * */
    @Column
    private Integer virtualViewCount;
    /*
    * 圈子iD
    * */
    @Column
    private Integer groupPlanId;
    @Column
    private String groupPlanName;
    /*是否自动评论 0 否 1是*/
    @Column
    private Integer isAutoComment;
    /*是否自动修改点赞 0 否 1是*/
    @Column
    private Integer isAutoGood;
    /*是否修改自动浏览次数 0 否 1是*/
    @Column
    private Integer isAutoView;
    /*自动评论次数*/
    @Column
    private Integer autoCommentCount;
    /*上次自动评论时间*/
    @Column
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime autoCommentTime;
    /*下次评论间隔时间（分钟）*/
    @Column
    private Integer nextCommentInterval;

    @Transient
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime executeTime;

    public Talk() {
    }

}
