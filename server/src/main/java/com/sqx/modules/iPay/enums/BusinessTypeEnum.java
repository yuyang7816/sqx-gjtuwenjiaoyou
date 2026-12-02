package com.sqx.modules.iPay.enums;

/**
 * @author chengming
 * @since 2025/4/14
 */
public enum BusinessTypeEnum {

    RECHARGE(1, "充值"),
    VIP(2, "会员"),
    RECHARGE_COIN(7, "充值金币")
    ;

    private final Integer code;
    private final String desc;

    BusinessTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
