package com.sqx.modules.banner.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * banner国际化表
 * @TableName banner_i18n
 */
@TableName(value = "banner_i18n")
@Data
public class BannerI18n implements Serializable {
    /**
     * id
     */
    @TableField(value = "banner_id")
    private Long bannerId;

    /**
     * 名称
     */
    @TableField(value = "banner_name")
    private String bannerName;

    /**
     * 描述
     */
    @TableField(value = "banner_describes")
    private String bannerDescribes;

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