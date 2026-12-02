package com.sqx.modules.iPay.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.paypal.http.HttpResponse;
import com.paypal.orders.Capture;
import com.paypal.orders.Order;
import com.paypal.orders.PurchaseUnit;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.iPay.constants.PayCommonInfoCode;
import com.sqx.modules.iPay.param.PaymentParam;
import com.sqx.modules.iPay.service.CallbackBusinessService;
import com.sqx.modules.iPay.service.PayPalCheckoutService;
import com.sqx.modules.iPay.utils.CaptureOrder;
import com.sqx.modules.iPay.utils.CreateOrder;
import com.sqx.modules.pay.dao.PayDetailsDao;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.utils.OrderNoUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/14
 */
@Slf4j
@Service
public class PayPalCheckoutServiceImpl implements PayPalCheckoutService {
    @Autowired
    private CallbackBusinessService callbackBusinessService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private PayDetailsDao payDetailsDao;
    @Autowired
    private CoinTypeService coinTypeService;
    @Autowired
    private PayClassifyService payClassifyService;


    @Override
    public Result pay(Long userId, PaymentParam paymentParam) {
        BigDecimal payMoney;
        PayDetails payDetails;
        JSONObject params = paymentParam.getParams();
        if (paymentParam.getPayType() == 1) {
            //金币类型id
            Integer coinId = params.getInteger("coinId");
            //支付方式 4 支付宝 app 5 支付宝 H5
            Integer paymentType = params.getInteger("paymentType");
            BigDecimal payRmbMoney = null;
            BigDecimal coinNum = null;
            if (ObjectUtil.isNull(coinId)){
                //金币类型id为空
                //otherCoin RMB
                BigDecimal peyMoney = paymentParam.getMoney();
                if (ObjectUtil.isNull(peyMoney)){
                    //return Result.error("请选择要充值的金币或手动输入充值金额");
                    return Result.error("10179");
                }else {
                    //RMB和金币转换比例
                    String value = commonInfoService.findOne(949).getValue();
                    BigDecimal bigDecimal = new BigDecimal(value);

                    coinNum = peyMoney.divide(bigDecimal,0, RoundingMode.HALF_UP);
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
            payDetails = new PayDetails();
            payDetails.setOrderId(generalOrder);
            payDetails.setMoney(payRmbMoney.doubleValue());
            payDetails.setState(0);
            //支付类型
            payDetails.setClassify(paymentType);
            payDetails.setUserId(userId);
            payDetails.setType(7);
            payDetails.setCreateTime(DateUtils.format(new Date()));
            payDetails.setRemark(String.valueOf(coinNum));

            String redirectUrl = params.getString("redirectUrl");
            JSONObject extendJson = new JSONObject();
            extendJson.put("redirectUrl", redirectUrl);
            payDetails.setExtend(extendJson.toJSONString());
            payDetailsDao.insert(payDetails);

        } else if (paymentParam.getPayType() == 2) {
            Long payClassifyId = params.getLong("payClassifyId");
            //支付方式 4 支付宝 app 5 支付宝 H5
            Integer paymentType = params.getInteger("paymentType");

            if(payClassifyId!=null){
                paymentParam.setMoney(payClassifyService.getById(payClassifyId).getPrice());
            }
            String generalOrder = OrderNoUtils.getGeneralOrder();
            payDetails=new PayDetails();
            payDetails.setState(0);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            payDetails.setCreateTime(sdf.format(new Date()));
            payDetails.setOrderId(generalOrder);
            payDetails.setUserId(userId);
            payDetails.setMoney(paymentParam.getMoney().doubleValue());
            payDetails.setClassify(paymentType);
            payDetails.setType(1);
            payDetails.setParentId(payClassifyId);
            payDetailsDao.insert(payDetails);
        } else {
            throw new SqxException("不支持的支付方式");
        }

        payMoney = BigDecimal.valueOf(payDetails.getMoney());
        String baseDomain = commonInfoService.getValue(PayCommonInfoCode.BASE_DOMAIN_CODE);
        String successUrl = baseDomain + "/sqx_fast/app/paypal/paypalCallback";
        String cancelUrl = baseDomain + "/sqx_fast/app/paypal/notifyCancel";
        String body = commonInfoService.getValue(12);
        String clientId = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_CLIENT_ID_CODE);
        String clientSecret = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_CLIENT_SECRET_CODE);
        String mode = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_MODE_CODE);
        String payment = "";
        try {
            payment = new CreateOrder().createOrder(clientId,clientSecret,mode,body,payDetails.getOrderId(),payDetails.getMoney().toString(),successUrl,cancelUrl,params.getInteger("payWay"));
        } catch (IOException e) {
            e.printStackTrace();
            log.error("获取订单信息异常:"+e.getMessage(),e);
        }

        log.info("支付金额：" + payMoney);
        return Result.success(payment);
    }

    @Override
    public String callback(String token, String PayerID, HttpServletResponse response) {
        log.info("开始paypal回调");
        String clientId = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_CLIENT_ID_CODE);
        String clientSecret = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_CLIENT_SECRET_CODE);
        String mode = commonInfoService.getValue(PayCommonInfoCode.PAYPAL_MODE_CODE);

        try {
            //请求PayPal接口 进行扣款操作
            HttpResponse<Order> orderHttpResponse = new CaptureOrder().captureOrder(token, clientId, clientSecret, mode);

            for (PurchaseUnit purchaseUnit : orderHttpResponse.result().purchaseUnits()) {
                for (Capture capture : purchaseUnit.payments().captures()) {
                    log.info("paypal流水号: {}", capture.id());
                    log.info("支付状态: {}", capture.status());
                    log.info("订单号: {}", capture.invoiceId());

                    String outTradeNo = capture.id();
                    String orderNo = capture.invoiceId();
                    String paymentStatus = capture.status();

                    String redirectUrl =  getRedirectUrl(orderNo);

                    if("COMPLETED".equals(paymentStatus)) {
                        // 业务处理
                        callbackBusinessService.process(orderNo, outTradeNo);
                        log.info("支付成功,状态为=COMPLETED");
                        response.sendRedirect(redirectUrl);
                        return "success";
                    }

                    if("REFUNDED".equals(paymentStatus)) {
                        // 业务处理 TODO
                        log.info("退款成功");
                        response.sendRedirect(redirectUrl);
                        return "success";
                    }

                    if("PENDING".equals(paymentStatus)) {
                        // 业务处理 TODO
                        log.info("订单支付成功,状态为=PENDING");
                        response.sendRedirect(redirectUrl);
                        return "success";
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        return "fail";
    }

    private String getRedirectUrl(String orderNo) {
        PayDetails payDetails = getPayDetails(orderNo);
        if (Objects.isNull(payDetails)) {
            throw new SqxException("支付详情不存在");
        }

        JSONObject extend = JSONObject.parseObject(payDetails.getExtend());
        String redirectUri = extend.getString("redirectUrl");
        if (StringUtils.isBlank(redirectUri)) {
            throw new SqxException("重定向地址不存在");
        }

        String domain = commonInfoService.getValue(PayCommonInfoCode.BASE_DOMAIN_CODE);
        //String domain = "http://192.168.0.123:8080";

        return domain + redirectUri;
    }

    private PayDetails getPayDetails(String orderNo) {
        QueryWrapper<PayDetails> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(PayDetails::getOrderId, orderNo);

        return payDetailsDao.selectOne(queryWrapper);
    }
}
