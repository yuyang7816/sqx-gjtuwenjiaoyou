package com.sqx.modules.pay.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/9 9:26
 */
@Data
public class AliPayFormVO {
    private String applyNo;
    private BigDecimal payMoney;
    // 4app支付宝 5h5支付宝
    private Integer paymentType;
}
