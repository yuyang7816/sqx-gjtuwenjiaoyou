package com.sqx.modules.iPay.param;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/3/26 10:58
 */
@Data
public class PaymentParam {
    /**
     * 金额
     */
    private BigDecimal money;

    /**
     * 1h5 2app
     */
    private Integer payWay;

    /**
     * 1金币充值 2购买vip 3 版权购买
     */
    private Integer payType;

    /**
     * 自定义参数
     */
    private JSONObject params;
}
