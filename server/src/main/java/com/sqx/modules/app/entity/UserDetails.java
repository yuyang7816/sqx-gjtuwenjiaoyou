package com.sqx.modules.app.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @description user_details
 * @author fang
 * @date 2023-09-27
 */
@Data
@ApiModel("用户")
@TableName("tb_user")
public class UserDetails implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    /**
     * 用户详细信息审核
     */
    private Long userDetailsId;

    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 相册
     */
    private String photo;

    /**
     * 自我介绍
     */
    private String content;

    /**
     * 电话
     */
    private String phone;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 状态 1待审核 2审核成功 3审核失败
     */
    private Integer status;

    /**
     * 审核原因
     */
    private String auditContent;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;

    public UserDetails() {}
}