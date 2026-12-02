package com.sqx.modules.iPay.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.DateUtils;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.pay.dao.PayDetailsDao;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.iPay.constants.PayCommonInfoCode;
import com.sqx.modules.iPay.service.CallbackBusinessService;
import com.sqx.modules.iPay.service.StripeService;
import com.sqx.modules.iPay.utils.StripeUtil;
import com.sqx.modules.iPay.param.PaymentParam;
import com.sqx.modules.utils.OrderNoUtils;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/15
 */
@Slf4j
@Service
public class StripeServiceImpl implements StripeService {

    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private CallbackBusinessService callbackBusinessService;
    @Autowired
    private PayDetailsDao payDetailsDao;
    @Autowired
    private CoinTypeService coinTypeService;
    @Autowired
    private PayClassifyService payClassifyService;

    @Override
    public Result pay(Long userId, PaymentParam paymentParam) {
        PayDetails payDetails;
        JSONObject params = paymentParam.getParams();
        if (paymentParam.getPayType() == 1) {
            //金币类型id
            Integer coinId = params.getInteger("coinId");
            //支付方式 4 支付宝 app 5 支付宝 H5
            Integer paymentType = params.getInteger("paymentType");
            BigDecimal payRmbMoney;
            BigDecimal coinNum;
            if (ObjectUtil.isNull(coinId)) {
                //金币类型id为空
                //otherCoin RMB
                BigDecimal peyMoney = paymentParam.getMoney();
                if (ObjectUtil.isNull(peyMoney)) {
                    //return Result.error("请选择要充值的金币或手动输入充值金额");
                    return Result.error("10179");
                } else {
                    //RMB和金币转换比例
                    String value = commonInfoService.findOne(949).getValue();
                    BigDecimal bigDecimal = new BigDecimal(value);

                    coinNum = peyMoney.divide(bigDecimal, 0, RoundingMode.HALF_UP);
                    //计算出充值的金币价格
                    payRmbMoney = peyMoney;
                }
            } else {
                CoinType coinType = coinTypeService.getById(coinId);
                coinNum = BigDecimal.valueOf(coinType.getCoinValue());
                if (ObjectUtil.isNull(coinType)) {
                    //return Result.error("未查询到充值金币金额类型！");
                    return Result.error("10180");
                }
                payRmbMoney = coinType.getPrice();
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

            if (payClassifyId != null) {
                paymentParam.setMoney(payClassifyService.getById(payClassifyId).getPrice());
            }
            String generalOrder = OrderNoUtils.getGeneralOrder();
            payDetails = new PayDetails();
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

        String domain = commonInfoService.findOne(19).getValue();

        String redirectUrl = params.getString("redirectUrl");
        String successUrl = domain + redirectUrl;
        String cancelUrl = domain + "/sqx_fast/app/stripe/notifyCancel";
        Integer payChannel = params.getInteger("payWay");

        String apiKey = commonInfoService.findOne(PayCommonInfoCode.STRIPE_API_KEY_CODE).getValue();
        String res = StripeUtil.stripePay(apiKey, payDetails.getOrderId(), domain, BigDecimal.valueOf(payDetails.getMoney()), payChannel, successUrl, cancelUrl);
        return Result.success(res);
    }


    @Override
    public void callback(HttpServletRequest request, HttpServletResponse response) {
        log.info("开始stripe回调");
        String endpointSecret = commonInfoService.findOne(PayCommonInfoCode.STRIPE_SIGN_CODE).getValue();

        Event event = null;
        try {
            String sigHeader = request.getHeader("Stripe-Signature");
            log.debug("sigHeader: {}", sigHeader);

            String payload = getRequestPostStr(request);
            log.debug("payload: {}", payload);

            event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
        } catch (SignatureVerificationException | IOException e) {
            e.printStackTrace();
            response.setStatus(400);
            return;
        }

        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        JSONObject data = JSONObject.parseObject(dataObjectDeserializer.getRawJson());
        log.info("event type -> {}", event.getType());

        // Handle the event
        switch (event.getType()) {
            case "payment_intent.created": {
                // 创建支付订单成功
                break;
            }
            case "payment_intent.succeeded": {
                // 用户支付订单成功

                break;
            }
            case "checkout.session.completed": {
                // 用户支付订单完成, 执行业务逻辑
                Map metadata = (Map) data.get("metadata"); // 自定义的参数
                String orderNo = metadata.get("orderNo").toString();
                String tradeNo = data.getString("payment_intent");

                callbackBusinessService.process(orderNo, tradeNo);
                break;
            }
            case "charge.refunded": {
                //发起退款时(告诉银行我要退款)
                break;
            }
            case "charge.refund.updated": {
                //用户收到退款(银行退款到账) 正常情况下会返回对象
                break;
            }
            case "charge.succeeded": {

                break;
            }
            default: {
                log.error("Unhandled event type: {}", event.getType());
                response.setStatus(400);
                return;
            }
        }

        response.setStatus(200);
    }

    public String getRequestPostStr(HttpServletRequest request) throws IOException {
        byte[] buffer = getRequestPostBytes(request);
        if (Objects.isNull(buffer)) {
            log.error("stripe回调失败, 请求头为空");
            throw new RuntimeException();
        }

        String charEncoding = request.getCharacterEncoding();
        if (charEncoding == null) {
            charEncoding = "UTF-8";
        }

        return new String(buffer, charEncoding);
    }

    public byte[] getRequestPostBytes(HttpServletRequest request) throws IOException {
        int contentLength = request.getContentLength();
        if (contentLength < 0) {
            return null;
        }

        byte[] buffer = new byte[contentLength];
        for (int i = 0; i < contentLength; ) {
            int readlen = request.getInputStream().read(buffer, i, contentLength - i);
            if (readlen == -1) {
                break;
            }

            i += readlen;
        }

        return buffer;
    }
}
