package com.sqx.modules.comment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description virtual_comment_classify
 * @author fang
 * @date 2024-04-07
 */
@Data
public class VirtualCommentClassify implements Serializable {

    private static final long serialVersionUID = 1L;


    /**
     * 虚拟评论分类id
     */
    @TableId(type = IdType.AUTO)
    private Long virtualCommentClassifyId;

    /**
     * 分类名称
     */
    private String virtualCommentClassifyName;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 上级id
     */
    private Long parentId;

    /**
     * 创建时间
     */
    private String createTime;

    @TableField(exist = false)
    private List<VirtualCommentClassify> virtualCommentClassifyList;

    @TableField(exist = false)
    private List<VirtualComment> virtualCommentList;

}