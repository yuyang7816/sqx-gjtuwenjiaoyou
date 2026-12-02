package com.sqx.modules.coin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户金币余额(UserCoinBalance)实体类
 *
 * @author makejava
 * @since 2024-04-11 11:12:06
 */
@Data
public class UserCoinBalance implements Serializable {
    private static final long serialVersionUID = -21742515610994803L;

    @TableId(type = IdType.AUTO)
    private Integer id;

    private BigDecimal coinBalance;

    private Long userId;


}

