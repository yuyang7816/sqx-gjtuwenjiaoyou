package com.sqx.modules.pay.controller.app;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.CertAlipayRequest;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.pay.config.AliPayConstants;
import com.sqx.modules.pay.dao.PayDetailsDao;
import com.sqx.modules.pay.entity.PayClassify;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.utils.OrderNoUtils;
import com.sqx.modules.vipDetails.entity.VipDetails;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 支付宝支付处理--暂不做同步处理、回调方式使用异步
 */
@Slf4j
@RestController
@Api(value = "支付宝支付", tags = {"支付宝支付"})
@RequestMapping("/app/aliPay")
public class AliPayController {

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private IVipDetailsService vipDetailsService;
    @Autowired
    private PayDetailsDao payDetailsDao;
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

    /**
     * 金币充值支付接口
     * @param userId
     * @param params
     * @return
     */
    @Login
    @ApiOperation("金币充值")
    @PostMapping("/rechargeCoin")
    public Result rechargeCoin(@RequestAttribute("userId")Long userId,@RequestBody JSONObject params){
        CommonInfo one = commonInfoService.findOne(19);
        String returnUrl = one.getValue() + "/#/my/wallet/chongzhi";
        CommonInfo one3 = commonInfoService.findOne(12);
        String name = one3.getValue();
        //金币类型id
        Integer coinId = params.getInteger("coinId");
        //支付方式 4 支付宝 app 5 支付宝 H5
        Integer paymentType = params.getInteger("paymentType");
        BigDecimal payRmbMoney = null;
        BigDecimal coinNum = null;
        if (ObjectUtil.isNull(coinId)){
            //金币类型id为空
            //otherCoin RMB
            BigDecimal peyMoney = params.getBigDecimal("ohterCoin");
            if (ObjectUtil.isNull(peyMoney)){
                //return Result.error("请选择要充值的金币或手动输入充值金额");
                return Result.error("10179");
            }else {
                //RMB和金币转换比例
                String value = commonInfoService.findOne(949).getValue();
                BigDecimal bigDecimal = new BigDecimal(value);

                coinNum = peyMoney.divide(bigDecimal,0,BigDecimal.ROUND_HALF_UP);
                //计算出充值的金币价格
                payRmbMoney = peyMoney;
            }
        }else {
            CoinType coinType = coinTypeService.getById(coinId);
            coinNum= BigDecimal.valueOf(coinType.getCoinValue());
            if (ObjectUtil.isNull(coinType)){
                //return Result.error("未查询到充值金币金额类型！");
                return Result.error("10180");
            }
            payRmbMoney=coinType.getPrice();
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
        payDetails.setType(7);
        payDetails.setCreateTime(DateUtils.format(new Date()));
        payDetails.setRemark(String.valueOf(coinNum));
        payDetailsDao.insert(payDetails);
        if (paymentType == 4){
            //支付宝app
            Result result = payApp(name, generalOrder, payRmbMoney.doubleValue());
            return result;
        }else {
            //支付宝H5
            Result result = payH5(name, generalOrder, payRmbMoney.doubleValue(), returnUrl);
            return result;
        }
    }


    @RequestMapping(value = "/notifyApp", method = RequestMethod.POST)
    @Transactional(rollbackFor = Exception.class)
    public void notifyApp(HttpServletRequest request, HttpServletResponse response) {
        //获取支付宝POST过来反馈信息
        Map<String, String> params = new HashMap<String, String>();
        Map requestParams = request.getParameterMap();
        for (Iterator iter = requestParams.keySet().iterator(); iter.hasNext(); ) {
            String name = (String) iter.next();
            String[] values = (String[]) requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i]
                        : valueStr + values[i] + ",";
            }
            //乱码解决，这段代码在出现乱码时使用。
            //valueStr = new String(valueStr.getBytes("ISO-8859-1"), "utf-8");
            params.put(name, valueStr);
        }
        try {
            log.info("回调成功！！！");
            boolean flag = AlipaySignature.rsaCheckV1(params, commonInfoService.findOne(64).getValue(), AliPayConstants.CHARSET, "RSA2");
//            boolean flag = AlipaySignature.rsaCheckV1(params, commonInfoService.findOne(9999).getValue(), AliPayConstants.CHARSET, "RSA2");
            log.info(flag + "回调验证信息");
            if (flag) {
                String tradeStatus = params.get("trade_status");
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    reentrantReadWriteLock.writeLock().lock();
                    try {
                        //支付宝返回的订单编号
                        String outTradeNo = params.get("out_trade_no");
                        log.error(outTradeNo);
                        //支付宝支付单号
                        String tradeNo = params.get("trade_no");
                        PayDetails payDetails = payDetailsDao.selectByOrderId(outTradeNo);
                        if (payDetails != null) {
                            if (payDetails.getState() == 0) {
                                payDetailsDao.updateState(payDetails.getId(), 1, sdf.format(new Date()), tradeNo);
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
                                    //userMoneyDetails.setContent("支付宝收益");
                                    //userMoneyDetails.setTitle("充值收益："+money);
                                    userMoneyDetails.setType(1);
                                    userMoneyDetails.setState(2);
                                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    userMoneyDetails.setCreateTime(simpleDateFormat.format(new Date()));
                                    userMoneyDetailsService.saveTranslation(userMoneyDetails, "10181", new String[]{String.valueOf(money)}, "10182", null);
                                }else if (payDetails.getType() == 2) {
                                    vipDetailsService.vipCallback(payDetails.getUserId(), payDetails.getParentId(), payDetails.getClassify());
                                }else if (payDetails.getType() == 7) {
                                    rechargeCoinCallBack(payDetails);
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        log.error("支付宝回调异常：" + e.getMessage());
                    } finally {
                        reentrantReadWriteLock.writeLock().unlock();
                    }
                }
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
            log.info("回调验证失败！！！");
        }
    }


    /**
     * 说明： 支付宝订单退款
     *
     * @return 公共返回参数 code,msg,   响应参数实例: https://docs.open.alipay.com/api_1/alipay.trade.refund
     */
    @PostMapping("/refundMoney")
    @ApiOperation("退款")
    public String alipayRefund(BigDecimal payMoney, String ordersNo, String tradeNo) {
        AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", commonInfoService.findOne(63).getValue(), commonInfoService.findOne(65).getValue(), "json", AliPayConstants.CHARSET, commonInfoService.findOne(64).getValue(), "RSA2");
        AlipayTradeRefundRequest alipay_request = new AlipayTradeRefundRequest();
        AlipayTradeRefundModel model = new AlipayTradeRefundModel();
        model.setOutTradeNo(ordersNo);//订单编号
        model.setTradeNo(tradeNo);//支付宝订单交易号
        model.setRefundAmount(payMoney.toString());//退款金额 不得大于订单金额
        model.setRefundReason("取消");//退款说明
        model.setOutRequestNo(ordersNo);//标识一次退款请求，同一笔交易多次退款需要保证唯一，如需部分退款，则此参数必传。
        alipay_request.setBizModel(model);
        try {
            AlipayTradeRefundResponse alipay_response = alipayClient.execute(alipay_request);
            String alipayRefundStr = alipay_response.getBody();
            log.info(alipayRefundStr);
            if (StringUtils.isNotBlank(alipayRefundStr)) {
                JSONObject jsonObject = JSON.parseObject(alipayRefundStr);
                JSONObject alipay_trade_refund_response = jsonObject.getJSONObject("alipay_trade_refund_response");
                String code1 = alipay_trade_refund_response.getString("code");
                if ("10000".equals(code1)) {
                    PayDetails payDetails = payDetailsDao.selectByOrderId(ordersNo);
                    payDetails.setState(3);
                    payDetailsDao.updateById(payDetails);
                }
            }
            return alipayRefundStr;
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        return null;
    }


    public String getGeneralOrder() {
        Date date = new Date();
        String newString = String.format("%0" + 4 + "d", (int) ((Math.random() * 9 + 1) * 1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format + newString;
    }

    public Result payApp(String name, String generalOrder, Double money) {
        CommonInfo one = commonInfoService.findOne(19);
        String url = one.getValue() + "/sqx_fast/app/aliPay/notifyApp";
        String result = "";
        CommonInfo payWay = commonInfoService.findOne(299);
        try {
            if ("1".equals(payWay.getValue())) {
                //构造client
                CertAlipayRequest certAlipayRequest = new CertAlipayRequest();
                //设置网关地址
                certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");
                //设置应用Id
                certAlipayRequest.setAppId(commonInfoService.findOne(63).getValue());
                //设置应用私钥
                certAlipayRequest.setPrivateKey(commonInfoService.findOne(65).getValue());
                //设置请求格式，固定值json
                certAlipayRequest.setFormat("json");
                //设置字符集
                certAlipayRequest.setCharset(AliPayConstants.CHARSET);
                //设置签名类型
                certAlipayRequest.setSignType(AliPayConstants.SIGNTYPE);
                CommonInfo urls = commonInfoService.findOne(300);
                certAlipayRequest.setCertPath(urls.getValue() + "/appCertPublicKey.crt"); //应用公钥证书路径（app_cert_path 文件绝对路径）
                certAlipayRequest.setAlipayPublicCertPath(urls.getValue() + "/alipayCertPublicKey_RSA2.crt"); //支付宝公钥证书文件路径（alipay_cert_path 文件绝对路径）
                certAlipayRequest.setRootCertPath(urls.getValue() + "/alipayRootCert.crt");  //支付宝CA根证书文件路径（alipay_root_cert_path 文件绝对路径）
                //构造client
                AlipayClient alipayClient = new DefaultAlipayClient(certAlipayRequest);

                //实例化具体API对应的request类,类名称和接口名称对应,当前调用接口名称：alipay.trade.app.pay
                AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
                //SDK已经封装掉了公共参数，这里只需要传入业务参数。以下方法为sdk的model入参方式(model和biz_content同时存在的情况下取biz_content)。
                AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
                model.setBody(name);
                model.setSubject(name);
                model.setOutTradeNo(generalOrder);
                model.setTimeoutExpress("30m");
                model.setTotalAmount(money + "");
                model.setProductCode("QUICK_MSECURITY_PAY");
                request.setBizModel(model);
                request.setNotifyUrl(url);
                //这里和普通的接口调用不同，使用的是sdkExecute
                AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
                if (response.isSuccess()) {
                    result = response.getBody();
                } else {
                    //return Result.error("获取订单失败！");
                    return Result.error("10183");
                }
                return Result.success().put("data", result);
            } else {
                //实例化客户端
                AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", commonInfoService.findOne(63).getValue(), commonInfoService.findOne(65).getValue(), "json", AliPayConstants.CHARSET, commonInfoService.findOne(64).getValue(), "RSA2");
                //实例化具体API对应的request类,类名称和接口名称对应,当前调用接口名称：alipay.trade.app.pay
                AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
                //SDK已经封装掉了公共参数，这里只需要传入业务参数。以下方法为sdk的model入参方式(model和biz_content同时存在的情况下取biz_content)。
                AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
                model.setBody(name);
                model.setSubject(name);
                model.setOutTradeNo(generalOrder);
                model.setTimeoutExpress("30m");
                model.setTotalAmount(String.valueOf(money));
                model.setProductCode("QUICK_MSECURITY_PAY");
                request.setBizModel(model);
                request.setNotifyUrl(url);
                AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
                if (response.isSuccess()) {
                    result = response.getBody();
                } else {
                    //return Result.error("获取订单失败！");
                    return Result.error("10183");
                }
                return Result.success().put("data", result);
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        //return Result.error(-100, "获取订单失败！");
        return Result.error(-100, "10183");
    }

    public Result payH5(String name, String generalOrder, Double money, String returnUrl) {
        CommonInfo payWay = commonInfoService.findOne(299);
        CommonInfo one = commonInfoService.findOne(19);
        String url = one.getValue() + "/sqx_fast/app/aliPay/notifyApp";
        try {
            if ("1".equals(payWay.getValue())) {
                //构造client
                CertAlipayRequest certAlipayRequest = new CertAlipayRequest();
                //设置网关地址
                certAlipayRequest.setServerUrl("https://openapi.alipay.com/gateway.do");
                //设置应用Id
                certAlipayRequest.setAppId(commonInfoService.findOne(63).getValue());
                //设置应用私钥
                certAlipayRequest.setPrivateKey(commonInfoService.findOne(65).getValue());
                //设置请求格式，固定值json
                certAlipayRequest.setFormat("json");
                //设置字符集
                certAlipayRequest.setCharset(AliPayConstants.CHARSET);
                //设置签名类型
                certAlipayRequest.setSignType(AliPayConstants.SIGNTYPE);
                CommonInfo urls = commonInfoService.findOne(300);
                certAlipayRequest.setCertPath(urls.getValue() + "/appCertPublicKey.crt"); //应用公钥证书路径（app_cert_path 文件绝对路径）
                certAlipayRequest.setAlipayPublicCertPath(urls.getValue() + "/alipayCertPublicKey_RSA2.crt"); //支付宝公钥证书文件路径（alipay_cert_path 文件绝对路径）
                certAlipayRequest.setRootCertPath(urls.getValue() + "/alipayRootCert.crt");  //支付宝CA根证书文件路径（alipay_root_cert_path 文件绝对路径）
                //构造client
                AlipayClient alipayClient = new DefaultAlipayClient(certAlipayRequest);
                AlipayTradeWapPayRequest alipayRequest = new AlipayTradeWapPayRequest();
                JSONObject order = new JSONObject();
                order.put("out_trade_no", generalOrder); //订单号
                order.put("subject", name); //商品标题
                order.put("product_code", "QUICK_WAP_WAY");
                order.put("body", name);//商品名称
                order.put("total_amount", money + ""); //金额
                alipayRequest.setBizContent(order.toString());
                alipayRequest.setNotifyUrl(url); //在公共参数中设置回跳和通知地址
                alipayRequest.setReturnUrl(returnUrl); //线上通知页面地址
                String result = alipayClient.pageExecute(alipayRequest).getBody();
                return Result.success().put("data", result);
            } else {
                AlipayClient alipayClient = new DefaultAlipayClient("https://openapi.alipay.com/gateway.do", commonInfoService.findOne(63).getValue(), commonInfoService.findOne(65).getValue(), "json", AliPayConstants.CHARSET, commonInfoService.findOne(64).getValue(), "RSA2");
                AlipayTradeWapPayRequest alipayRequest = new AlipayTradeWapPayRequest();
                JSONObject order = new JSONObject();
                order.put("out_trade_no", generalOrder); //订单号
                order.put("subject", name); //商品标题
                order.put("product_code", "QUICK_WAP_WAY");
                order.put("body", name);//商品名称
                order.put("total_amount", money); //金额
                alipayRequest.setBizContent(order.toString());
                //在公共参数中设置回跳和通知地址
                alipayRequest.setNotifyUrl(url);
                //通知页面地址
                alipayRequest.setReturnUrl(returnUrl);
                String form = alipayClient.pageExecute(alipayRequest).getBody();
                return Result.success().put("data", form);
            }
        } catch (AlipayApiException e) {
            log.error("CreatPayOrderForH5", e);
        }
        //return Result.error("获取订单信息错误！");
        return Result.error("10184");
    }

    /**
     * 购买vip
     *
     * @param userId
     * @param id
     * @param classify
     * @return
     */
    public Result buyVip(Long userId, Long id, Integer classify) {
        CommonInfo one = commonInfoService.findOne(19);
        CommonInfo one3 = commonInfoService.findOne(12);
        String name = one3 == null ? "开通会员" : one3.getValue();
        String returnUrl = one.getValue() + "/pages/task/recharge";

        VipDetails vipDetails = vipDetailsService.getById(id);
        if (vipDetails == null || vipDetails.getIsEnable() == 0) {
            //return Result.error("当前会员类型不存在或未启用!");
            return Result.error("10185");
        }
        String generalOrder = getGeneralOrder();
        PayDetails payDetails = new PayDetails();
        payDetails.setState(0);
        payDetails.setCreateTime(DateUtils.format(new Date()));
        payDetails.setOrderId(generalOrder);
        payDetails.setUserId(userId);
        payDetails.setParentId(id);
        payDetails.setMoney(vipDetails.getMoney().doubleValue());
        payDetails.setClassify(classify);
        payDetails.setType(2);
        payDetailsDao.insert(payDetails);
        if (classify == 4) {
            return payApp(name, generalOrder, payDetails.getMoney());
        }
        return payH5(name, generalOrder, payDetails.getMoney(), returnUrl);
    }

    @PostMapping("/payMoney")
    @ApiOperation("支付金币")
    public Result buyVip(@RequestAttribute Long userId, Long payClassifyId, BigDecimal money,Integer classify) {
        CommonInfo one = commonInfoService.findOne(19);
        CommonInfo one3 = commonInfoService.findOne(12);
        String name = one3.getValue();
        String returnUrl = one.getValue();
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
        if (classify == 4) {
            return payApp(name, generalOrder, payDetails.getMoney());
        }
        return payH5(name, generalOrder, payDetails.getMoney(), returnUrl);
    }


    public void rechargeCoinCallBack(PayDetails payDetails) {
        Long userId = payDetails.getUserId();
        String remark = payDetails.getRemark();
        //充值的金币数量
        Integer coinValue = Integer.valueOf(remark);
        //支付的钱
        BigDecimal rechargeCoin = new BigDecimal(payDetails.getMoney());
        UserCoinBalance userCoinBalance = userCoinBalanceService.queryByUserId(userId);
        if (ObjectUtil.isNull(userCoinBalance)){
            UserCoinBalance userCoinBalance1 = new UserCoinBalance();
            userCoinBalance1.setUserId(userId);
            userCoinBalance1.setCoinBalance(BigDecimal.valueOf(coinValue));
            userCoinBalanceService.save(userCoinBalance1);
        }else {
            BigDecimal coinBalance = userCoinBalance.getCoinBalance();
            BigDecimal add = coinBalance.add(BigDecimal.valueOf(coinValue));
            userCoinBalance.setCoinBalance(add);
            userCoinBalanceService.updateById(userCoinBalance);
        }
        saveUserMoneyDetails(userId,rechargeCoin,coinValue);
    }

    public void saveUserMoneyDetails(Long userId,BigDecimal moeny,Integer coinValue){
        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
        userMoneyDetails.setMoney(moeny);
        //userMoneyDetails.setTitle(BusinessEnum.PAY_TITLE_ZFB.getMsg());
        //userMoneyDetails.setContent("充值金币："+coinValue);
        //userMoneyDetails.setCoinNum(coinValue);
        userMoneyDetails.setType(BusinessEnum.MONEY_DETAILS_RECHARGE.getCode());
        userMoneyDetails.setClassify(5);
        userMoneyDetails.setState(BusinessEnum.MONEY_DETAILS_STATE_END.getCode());
        userMoneyDetails.setCreateTime(DateUtils.format(new Date()));
        userMoneyDetails.setUserId(userId);
        userMoneyDetails.setFlag(1);
        userMoneyDetailsService.saveTranslation(userMoneyDetails, "10186", null, "10187", new String[]{String.valueOf(coinValue)});
    }

}
