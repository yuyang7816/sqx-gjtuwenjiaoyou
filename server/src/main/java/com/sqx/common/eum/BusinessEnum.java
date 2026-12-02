package com.sqx.common.eum;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/11 13:06
 */
public enum BusinessEnum {

    ADD(1,"加"),
    SUBTRACT(2,"减"),
    KAIGUAN_N(0,"否"),
    KAIGUAN_Y(1,"是"),
    PAY_TITLE_ZFB(0,"支付宝充值"),
    PAY_TITLE_WX(0,"微信充值"),
    BUSSINESS_TITLE_COIN(1,"充值金币"),

    /*类型1充值 2.提现 3赠送礼物 4 接受礼物 5金币充值 6金币支出*/
    MONEY_DETAILS_RECHARGE(1,"充值"),
    MONEY_DETAILS_CASH(2,"提现"),
    MONEY_DETAILS_SEND(3,"赠送礼物"),
    MONEY_DETAILS_RECIVE(4,"收到礼物"),
    MONEY_DETAILS_COIN_IN(5,"金币充值/收入"),
    MONEY_DETAILS_COIN_OUT(6,"金币支出"),
    MONEY_DETAILS_UNLOCK_GROUP(12,"解锁群二维码"),
    MONEY_DETAILS_MERCHANT_INCOME(13,"商家收入"),

    MOENT_DTATILES_CLASSFIY_IN(5,"金币收入"),
    MOENT_DTATILES_CLASSFIY_OUT(6,"金币支出"),
    MOENT_DTATILES_CLASSFIY_TCONVERTRMB(11,"门票转换金额"),

    MONEY_DETAILS_CLASSIFY_COIN(5,"金币充值"),
    MONEY_DETAILS_STATE_ING(1,"待支付"),
    MONEY_DETAILS_STATE_END(2,"已到账"),
    MONEY_DETAILS_STATE_CANCLE(3,"取消"),
    BUSINESS_TYPE_COIN(7,"金币充值"),
    BUSINESS_TYPE_UNLOCK_GROUP(8,"解锁群二维码"),
    GROUP_CONFIG_STATUS_NORMAL(0,"正常"),
    GROUP_CONFIG_STATUS_DISABLE(1,"禁用"),
    GROUP_AUDIT_STATUS_ING(0,"待审核"),
    GROUP_AUDIT_STATUS_PASS(1,"审核通过"),
    GROUP_AUDIT_STATUS_refuse(1,"审核拒绝"),
    /*解锁状态（0未解锁，1解锁）*/
    GROUP_UNLOCK_STATUS_LOCK(0,"未解锁"),
    GROUP_UNLOCK_STATUS_UN(1,"解锁"),
    GROUP_PAY_ING(0,"群二维码解锁-待支付"),
    GROUP_PAY_ED(1,"群二维码解锁-已支付"),
    GROUP_PAY_FAILED(2,"群二维码解锁-失败"),
    /*群状态（0正常 1禁用 2过期 3人数已达最大）*/
    GROUP_STATUS_NORMAL(0,"群状态-正常"),
    GROUP_STATUS_DISABLE(1,"群状态-禁用"),
    GROUP_STATUS_EXPIRED(2,"群状态-过期"),
    GROUP_STATUS_MAXNUM(3,"群状态-人数已达最大"),
    GROUP_FREE_Y(0,"免费"),
    GROUP_FREE_N(1,"付费"),

    /*任务类型 1动态发布 2评论 3点赞*/
    TASK_TYPE_TALK(1,"动态发布"),
    TASK_TYPE_COMMONET(2,"评论动态"),
    TASK_TYPE_GOODS(3,"点赞"),
    TASK_TYPE_VIEW(4,"浏览"),
    TASK_TYPE_FOLLOW(5,"关注"),
    TASK_STATUS_UNDONE(0,"未完成"),
    TASK_STATUS_COMPLETE(1,"完成"),
    EXECUTE_STATUS_N(0,"不执行"),
    EXECUTE_STATUS_Y(1,"执行"),
    CIRCLE_STATUS_NORMAL(1,"正常"),
    CIRCLE_STATUS_BANNED(2,"封禁"),

    JOIN_STATUS_Y(1,"已加入"),
    JOIN_STATUS_N(0,"未加入"),
    ;

    private Integer code;
    private String msg;

    BusinessEnum(Integer code,String msg){
        this.code=code;
        this.msg=msg;
    }
    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
