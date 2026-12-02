package com.sqx.modules.pay.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.wxpay.sdk.WXPay;
import com.github.wxpay.sdk.WXPayConstants;
import com.github.wxpay.sdk.WXPayUtil;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.message.service.MessageService;
import com.sqx.modules.pay.config.WXConfig;
import com.sqx.modules.pay.dao.PayDetailsDao;
import com.sqx.modules.pay.entity.PayClassify;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.pay.service.WxService;
import com.sqx.modules.utils.*;
import com.sqx.modules.vipDetails.entity.VipDetails;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author fang
 * @date 2020/2/26
 */
@Service
@Slf4j
public class WxServiceImpl implements WxService {
    private static final String SPBILL_CREATE_IP = "127.0.0.1";
    private static final String TRADE_TYPE_APP = "APP";
    private static final String TRADE_TYPE_NATIVE = "NATIVE";
    private static final String TRADE_TYPE_JSAPI = "JSAPI";
    private static final String Wap = "MWEB";

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private PayDetailsDao payDetailsDao;
    @Autowired
    private IVipDetailsService vipDetailsService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private PayClassifyService payClassifyService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private CoinTypeService coinTypeService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;
    private ReentrantReadWriteLock reentrantReadWriteLock = new ReentrantReadWriteLock(true);

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public Result payMoney(Long userId, Long payClassifyId, BigDecimal money,Integer classify,HttpServletRequest request) throws Exception {
        if(payClassifyId!=null){
            money=payClassifyService.getById(payClassifyId).getPrice();
        }
        String generalOrder = getGeneralOrder();
        PayDetails payDetails=new PayDetails();
        payDetails.setState(0);
        payDetails.setCreateTime(sdf.format(new Date()));
        payDetails.setOrderId(generalOrder);
        payDetails.setUserId(userId);
        payDetails.setMoney(money.doubleValue());
        payDetails.setClassify(classify);
        payDetails.setType(1);
        payDetails.setParentId(payClassifyId);
        payDetailsDao.insert(payDetails);
        return pay(payDetails.getMoney(), classify, userId, generalOrder, request);
    }

    @Override
    public Result rechargeCoin(Long userId, JSONObject params, HttpServletRequest request) throws Exception {
        //金币类型id
        Integer coinId = params.getInteger("coinId");
        //支付方式 4 支付宝 app 5 支付宝 H5
        Integer paymentType = params.getInteger("paymentType");

        BigDecimal payRmbMoney = null;
        BigDecimal coinNum = null;
        if (ObjectUtil.isNull(coinId)) {
            //金币类型id为空
            payRmbMoney = params.getBigDecimal("ohterCoin");
            if (ObjectUtil.isNull(payRmbMoney)) {
                //return Result.error("请选择要充值的金币或手动输入充值金额");
                return Result.error("10189");
            } else {
                //RMB和金币转换比例
                String value = commonInfoService.findOne(949).getValue();
                BigDecimal bigDecimal = new BigDecimal(value);
                coinNum = payRmbMoney.divide(bigDecimal, 0, BigDecimal.ROUND_HALF_UP);

            }
        } else {
            CoinType coinType = coinTypeService.getById(coinId);
            coinNum = BigDecimal.valueOf(coinType.getCoinValue());
            if (ObjectUtil.isNull(coinType)) {
                //return Result.error("未查询到充值金币金额类型！");
                return Result.error("10190");
            }
            payRmbMoney = coinType.getPrice();
        }
        //生成订单编号
        String generalOrder = OrderNoUtils.getGeneralOrder();
        PayDetails payDetails = new PayDetails();
        payDetails.setOrderId(generalOrder);
        payDetails.setMoney(payRmbMoney.doubleValue());
        payDetails.setState(0);
        //支付类型
        payDetails.setClassify(paymentType);
        payDetails.setUserId(userId);
        payDetails.setType(BusinessEnum.BUSINESS_TYPE_COIN.getCode());
        payDetails.setCreateTime(DateUtils.format(new Date()));
        payDetails.setRemark(String.valueOf(coinNum));
        payDetailsDao.insert(payDetails);
        Result pay = pay(payRmbMoney.doubleValue(), paymentType, userId, generalOrder, request);
        return pay;
    }

    @Override
    public Result buyVip(Long userId, Long vipId, Integer classify, HttpServletRequest request) throws Exception {
        VipDetails vipDetails = vipDetailsService.getById(vipId);
        if (vipDetails == null || vipDetails.getIsEnable() == 0) {
            //return Result.error("当前会员类型不存在或未启用!");
            return Result.error("10191");
        }
        String generalOrder = getGeneralOrder();
        PayDetails payDetails = new PayDetails();
        payDetails.setState(0);
        payDetails.setCreateTime(DateUtils.format(new Date()));
        payDetails.setOrderId(generalOrder);
        payDetails.setUserId(userId);
        payDetails.setParentId(vipId);
        payDetails.setMoney(vipDetails.getMoney().doubleValue());
        payDetails.setClassify(classify);
        payDetails.setType(2);
        payDetailsDao.insert(payDetails);
        return pay(payDetails.getMoney(), classify, userId, generalOrder, request);
    }

    /**
     * 微信支付订单生成
     *
     * @param moneys     支付金额 带小数点
     * @param type       类型 1app微信 2微信公众号 3微信小程序
     * @param userId     用户id
     * @param outTradeNo 单号
     * @return
     * @throws Exception
     */
    private Result pay(Double moneys, Integer type, Long userId, String outTradeNo, HttpServletRequest request) throws Exception {
        //h5服务域名配置
        CommonInfo oneu = commonInfoService.findOne(19);
        String url;
        if (type == 3) {
            url = oneu.getValue() + "/sqx_fast/app/wxPay/notifyJsApi";
//            url = "https://40e74914s4.zicp.fun/sqx_fast/app/wxPay/notifyJsApi";
        } else if (type == 2 || type == 4) {
//            url = "https://40e74914s4.zicp.fun/sqx_fast/app/wxPay/notifyMp";
            url = oneu.getValue() + "/sqx_fast/app/wxPay/notifyMp";
        } else {
//            url =  "https://40e74914s4.zicp.fun/sqx_fast/app/wxPay/notify";
            url = oneu.getValue() + "/sqx_fast/app/wxPay/notify";
        }
        String currentTimeMillis = (System.currentTimeMillis() / 1000) + "";
        //后台服务名称
        CommonInfo one = commonInfoService.findOne(12);
        log.info("回调地址：" + url);
        Double mul = AmountCalUtils.mul(moneys, 100);
        String money = String.valueOf(mul.intValue());
        String generateNonceStr = WXPayUtil.generateNonceStr();
        WXConfig config = new WXConfig();
        //微信小程序APPID        微信公众号APPID
        if (type == 1) {
            config.setAppId(commonInfoService.findOne(74).getValue());
        } else if (type == 2 || type == 4) {
            config.setAppId(commonInfoService.findOne(5).getValue());
        } else {
            config.setAppId(commonInfoService.findOne(45).getValue());
        }
        //微信商户key
        config.setKey(commonInfoService.findOne(75).getValue());
        //微信商户号mchId
        config.setMchId(commonInfoService.findOne(76).getValue());
        WXPay wxpay = new WXPay(config);
        Map<String, String> data = new HashMap<>();
        data.put("appid", config.getAppID());
        data.put("mch_id", config.getMchID());
        data.put("nonce_str", generateNonceStr);
        String body = one.getValue();
        data.put("body", body);
        //生成商户订单号，不可重复
        data.put("out_trade_no", outTradeNo);
        data.put("total_fee", money);
        //自己的服务器IP地址
        data.put("spbill_create_ip", SPBILL_CREATE_IP);
        //异步通知地址（请注意必须是外网）
        data.put("notify_url", url);
        //交易类型

        if (type == 1) {
            data.put("trade_type", TRADE_TYPE_APP);
        } else if (type == 2) {
            data.put("trade_type", TRADE_TYPE_JSAPI);
        } else if (type == 3) {
            data.put("trade_type", TRADE_TYPE_JSAPI);
        } else {
            data.put("trade_type", Wap);
            data.put("spbill_create_ip", HttpClientUtil.getIpAddress(request));
        }
        //附加数据，在查询API和支付通知中原样返回，该字段主要用于商户携带订单的自定义数据
        data.put("attach", "");
        data.put("sign", WXPayUtil.generateSignature(data, config.getKey(),
                WXPayConstants.SignType.MD5));
        if (type == 3 || type == 2) {
            UserEntity userEntity = userService.queryByUserId(userId);
            if (type == 3) {
                if (StringUtils.isNotBlank(userEntity.getOpenId())) {
                    data.put("openid", userEntity.getOpenId());
                }
            } else {
                data.put("openid", userEntity.getWxOpenId());
            }
        }
        //使用官方API请求预付订单
        Map<String, String> response = wxpay.unifiedOrder(data);
        for (String key : response.keySet()) {
            log.info("微信支付订单微信返回参数：keys:" + key + "    value:" + response.get(key).toString());
        }
        if ("SUCCESS".equals(response.get("return_code"))) {//主要返回以下5个参数

            Map<String, String> param = new HashMap<>();
            if (type == 1) {
                param.put("appid", config.getAppID());
                param.put("partnerid", response.get("mch_id"));
                param.put("prepayid", response.get("prepay_id"));
                param.put("package", "Sign=WXPay");
                param.put("noncestr", generateNonceStr);
                param.put("timestamp", currentTimeMillis);
                param.put("sign", WXPayUtil.generateSignature(param, config.getKey(),
                        WXPayConstants.SignType.MD5));
                param.put("outtradeno", outTradeNo);
            } else if (type == 2 || type == 3) {
                param.put("appid", config.getAppID());
                param.put("partnerid", response.get("mch_id"));
                param.put("prepayid", response.get("prepay_id"));
                param.put("noncestr", generateNonceStr);
                param.put("timestamp", currentTimeMillis);
                    /*param.put("sign", WXPayUtil.generateSignature(param, config.getKey(),
                            WXPayConstants.SignType.MD5));*/
                String stringSignTemp = "appId=" + config.getAppID() + "&nonceStr=" + generateNonceStr + "&package=prepay_id=" + response.get("prepay_id") + "&signType=MD5&timeStamp=" + currentTimeMillis + "" + "&key=" + config.getKey();
                String sign = MD5Util.md5Encrypt32Upper(stringSignTemp).toUpperCase();
                param.put("sign", sign);
                param.put("outtradeno", outTradeNo);
                param.put("package", "prepay_id=" + response.get("prepay_id"));//给前端返回的值
                param.put("mweb_url", response.get("mweb_url"));
                param.put("trade_type", response.get("trade_type"));
                param.put("return_msg", response.get("return_msg"));
                param.put("result_code", response.get("result_code"));
                param.put("signType", "MD5");
            } else {
                param.put("mweb_url", response.get("mweb_url"));
            }
            return Result.success().put("data", param);
        }
        //return Result.error("获取订单失败");
        return Result.error("10183");
    }

    @Override
    public String payBack(String resXml, Integer type) {
        WXConfig config = null;
        try {
            config = new WXConfig();
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.error("进入回调了！！！");
        if (type == 1) {
            config.setAppId(commonInfoService.findOne(74).getValue());
        } else if (type == 2) {
            config.setAppId(commonInfoService.findOne(5).getValue());
        } else {
            config.setAppId(commonInfoService.findOne(45).getValue());
        }
        config.setKey(commonInfoService.findOne(75).getValue());
        config.setMchId(commonInfoService.findOne(76).getValue());
        WXPay wxpay = new WXPay(config);
        String xmlBack = "";
        Map<String, String> notifyMap = null;
        try {
            notifyMap = WXPayUtil.xmlToMap(resXml);         // 调用官方SDK转换成map类型数据
            if (wxpay.isPayResultNotifySignatureValid(notifyMap)) {//验证签名是否有效，有效则进一步处理
                log.error("验证成功！！！");
                String return_code = notifyMap.get("return_code");//状态
                String out_trade_no = notifyMap.get("out_trade_no");//商户订单号
                if (return_code.equals("SUCCESS")) {
                    log.error("验证成功222！！！");
                    if (out_trade_no != null) {
                        // 注意特殊情况：订单已经退款，但收到了支付结果成功的通知，不应把商户的订单状态从退款改成支付成功
                        // 注意特殊情况：微信服务端同样的通知可能会多次发送给商户系统，所以数据持久化之前需要检查是否已经处理过了，处理了直接返回成功标志
                        //业务数据持久化
                        log.error("订单号！！！" + out_trade_no);
                        reentrantReadWriteLock.writeLock().lock();
                        try {
                            PayDetails payDetails = payDetailsDao.selectByOrderId(out_trade_no);
                            if (payDetails.getState() == 0) {
                                payDetailsDao.updateState(payDetails.getId(), 1, sdf.format(new Date()), "");
                                if(payDetails.getType()==1){
                                    BigDecimal money=null;
                                    if(payDetails.getParentId()!=null){
                                        PayClassify payclassify = payClassifyService.getById(payDetails.getParentId());
                                        money=payclassify.getMoney();
                                    }else{
                                        BigDecimal rate = new BigDecimal(commonInfoService.findOne(1042).getValue());
                                        money=BigDecimal.valueOf(payDetails.getMoney()).multiply(rate);
                                    }
                                    userMoneyService.updateMoney(1,payDetails.getUserId(),money.doubleValue());
                                    UserMoneyDetails userMoneyDetails=new UserMoneyDetails();
                                    userMoneyDetails.setClassify(1);
                                    userMoneyDetails.setMoney(money);
                                    userMoneyDetails.setUserId(payDetails.getUserId());
                                    //userMoneyDetails.setContent("微信充值");
                                    //userMoneyDetails.setTitle("充值金币："+money);
                                    userMoneyDetails.setType(1);
                                    userMoneyDetails.setState(2);
                                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    userMoneyDetails.setCreateTime(simpleDateFormat.format(new Date()));
                                    userMoneyDetailsService.saveTranslation(userMoneyDetails, "10187", new String[]{String.valueOf(money)}, "10192", null);
                                }else if (payDetails.getType() == 2) {
                                    vipDetailsService.vipCallback(payDetails.getUserId(), payDetails.getParentId(), payDetails.getClassify());
                                }else if (payDetails.getType() == 7) {
                                    rechargeCoinCallBack(payDetails);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            log.error("微信支付回调异常：" + e.getMessage(), e);
                        } finally {
                            reentrantReadWriteLock.writeLock().unlock();
                        }
                        log.error("微信手机支付回调成功订单号:" + out_trade_no + "");
                        xmlBack = "<xml>" + "<return_code><![CDATA[SUCCESS]]></return_code>" + "<return_msg><![CDATA[OK]]></return_msg>" + "</xml> ";
                    } else {
                        log.error("微信手机支付回调成功订单号:" + out_trade_no + "");
                        xmlBack = "<xml>" + "<return_code><![CDATA[FAIL]]></return_code>" + "<return_msg><![CDATA[报文为空]]></return_msg>" + "</xml> ";
                    }
                } else {
                }
                return xmlBack;
            } else {
                // 签名错误，如果数据里没有sign字段，也认为是签名错误
                log.error("手机支付回调通知签名错误");
                xmlBack = "<xml>" + "<return_code><![CDATA[FAIL]]></return_code>" + "<return_msg><![CDATA[报文为空]]></return_msg>" + "</xml> ";
                return xmlBack;
            }
        } catch (Exception e) {
            log.error("手机支付回调通知失败" + e.getMessage(), e);
            xmlBack = "<xml>" + "<return_code><![CDATA[FAIL]]></return_code>" + "<return_msg><![CDATA[报文为空]]></return_msg>" + "</xml> ";
        }
        return xmlBack;
    }


    public String getGeneralOrder() {
        Date date = new Date();
        String newString = String.format("%0" + 4 + "d", (int) ((Math.random() * 9 + 1) * 1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format + newString;
    }


    @Override
    public boolean refund(BigDecimal payMoney, String ordersNo, Integer payWay) {
        WXConfigUtil config = null;
        String h5Url = commonInfoService.findOne(19).getValue().split("://")[1];
        String filePath = "/www/wwwroot/" + h5Url + "/service/apiclient_cert.p12";
        try {
            config = new WXConfigUtil(filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
        int commInfoId = 0;
        //支付方式 1微信app 2微信公众号 3微信小程序 4支付宝 5金额
        switch (payWay) {
            case 1:
                commInfoId = 74;
                break; //appId
            case 2:
                commInfoId = 5;
                break; //公众号id
            case 3:
                commInfoId = 45;
                break; //小程序id
        }
        config.setAppId(commonInfoService.findOne(commInfoId).getValue());
        config.setKey(commonInfoService.findOne(75).getValue());
        config.setMchId(commonInfoService.findOne(76).getValue());
        WXPay wxpay = new WXPay(config);
        Map<String, String> data = new HashMap<>();
        data.put("appid", config.getAppID());
        data.put("mch_id", config.getMchID());
        data.put("nonce_str", WXPayUtil.generateNonceStr());
        try {
            data.put("sign", WXPayUtil.generateSignature(data, config.getKey(), WXPayConstants.SignType.MD5));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        data.put("out_trade_no", ordersNo); //订单号,支付单号一致
        data.put("out_refund_no", ordersNo); //退款单号，同一笔用不同的退款单号
        double total_fee = 0.00;
        data.put("total_fee", new Double(payMoney.doubleValue() * 100).intValue() + ""); //1块等于微信支付传入100);
        data.put("refund_fee", new Double(payMoney.doubleValue() * 100).intValue() + ""); //1块等于微信支付传入100);
        //使用官方API退款
        try {
            Map<String, String> response = wxpay.refund(data);
            if ("SUCCESS".equals(response.get("return_code"))) {//主要返回以下5个参数
                log.error("退款成功！");
                PayDetails payDetails = payDetailsDao.selectByOrderId(ordersNo);
                payDetails.setState(3);
                payDetailsDao.updateById(payDetails);
                return true;
            } else {
                return false;
            }
        } catch (Exception e) {
            log.info("返回");
            e.printStackTrace();
            return false;
        }
    }


    public void rechargeCoinCallBack(PayDetails payDetails) {
        Long userId = payDetails.getUserId();
        String remark = payDetails.getRemark();
        //充值的金币数量
        Integer coinValue = Integer.valueOf(remark);
        //支付的钱
        BigDecimal rechargeCoin = new BigDecimal(payDetails.getMoney());
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(userId);
        if (ObjectUtil.isNull(userCoinBalance)) {
            UserCoinBalance userCoinBalance1 = new UserCoinBalance();
            userCoinBalance1.setUserId(userId);
            userCoinBalance1.setCoinBalance(BigDecimal.valueOf(coinValue));
            userCoinBalanceService.save(userCoinBalance1);
        } else {
            BigDecimal coinBalance = userCoinBalance.getCoinBalance();
            BigDecimal add = coinBalance.add(BigDecimal.valueOf(coinValue));
            userCoinBalance.setCoinBalance(add);
            userCoinBalanceService.updateById(userCoinBalance);
        }

        saveUserMoneyDetails(userId, rechargeCoin, coinValue);
    }

    public void saveUserMoneyDetails(Long userId, BigDecimal moeny, Integer coinValue) {
        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
        userMoneyDetails.setMoney(moeny);
        //userMoneyDetails.setTitle(BusinessEnum.PAY_TITLE_WX.getMsg());
        //userMoneyDetails.setContent("充值金币：" + coinValue);
        userMoneyDetails.setCoinNum(coinValue);
        userMoneyDetails.setType(BusinessEnum.MONEY_DETAILS_RECHARGE.getCode());
        userMoneyDetails.setClassify(5);
        userMoneyDetails.setState(BusinessEnum.MONEY_DETAILS_STATE_END.getCode());
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setUserId(userId);
        userMoneyDetails.setFlag(1);
        userMoneyDetailsService.saveTranslation(userMoneyDetails, "10192", null, "10187", new String[]{String.valueOf(coinValue)});
    }


}