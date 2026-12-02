package com.sqx.modules.helpCenter.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 助力任务分类国际化
 * @TableName help_classify_i18n
 */
@TableName(value ="help_classify_i18n")
@Data
public class HelpClassifyI18n implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 帮助分类id
     */
    @TableField(value = "help_classify_id")
    private Long helpClassifyId;

    /**
     * 帮助分类名称
     */
    @TableField(value = "classify_name")
    private String classifyName;

    /**
     * 语言类型
     */
    @TableField(value = "language_type")
    private String languageType;

    /**
     * 语言名称
     */
    @TableField(value = "language_name")
    private String languageName;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}