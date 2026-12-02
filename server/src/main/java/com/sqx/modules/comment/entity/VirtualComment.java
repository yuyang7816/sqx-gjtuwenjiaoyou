package com.sqx.modules.comment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

/**
 * @description virtual_comment
 * @author fang
 * @date 2024-04-07
 */
@Data
public class VirtualComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    /**
     * 虚拟评论id
     */
    private Long virtualCommentId;

    /**
     * 虚拟分类id
     */
    private Integer virtualCommentClassifyId;

    /**
     * 虚拟评论内容
     */
    private String virtualCommentContent;

    /**
     * 虚拟评论图片
     */
    private String virtualCommentImg;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 回复上级id
     */
    private Long parentId;

    /**
     * @好友用户id
     */
    private String userIdStr;


}
