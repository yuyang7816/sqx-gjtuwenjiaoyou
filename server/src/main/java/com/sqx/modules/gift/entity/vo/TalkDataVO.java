package com.sqx.modules.gift.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/25 15:54
 */
@Data
public class TalkDataVO {
    private Integer giftCount;
    private Integer popularValue;
    private BigDecimal totalCoin;
}
