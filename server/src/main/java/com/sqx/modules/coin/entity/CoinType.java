package com.sqx.modules.coin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 金币金额类型表(CoinType)实体类
 *
 * @author makejava
 * @since 2024-04-10 20:54:07
 */
@Data
public class CoinType implements Serializable {
    private static final long serialVersionUID = 999792032017280103L;
/**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
/**
     * 金币面额
     */
    private Integer coinValue;
/**
     * 金额（RMB）
     */
    private BigDecimal price;
    /*
    * 启用状态 0禁用 1启用
    * */
    private String coinStatus;
/**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
/**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
/**
     * 备注
     */
    private String remark;


}

