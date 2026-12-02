package com.sqx.modules.helpCenter.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 帮助文档国际化
 * @TableName help_word_i18n
 */
@TableName(value ="help_word_i18n")
@Data
public class HelpWordI18n implements Serializable {
    /**
     * id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long wordId;

    /**
     * 帮助标题
     */
    @TableField(value = "word_title")
    private String wordTitle;

    /**
     * 帮助文档内容
     */
    @TableField(value = "word_content")
    private String wordContent;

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