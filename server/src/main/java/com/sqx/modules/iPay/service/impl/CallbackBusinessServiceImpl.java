package com.sqx.modules.iPay.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.exception.SqxException;
import com.sqx.common.utils.DateUtils;
import com.sqx.modules.app.entity.UserMoneyDetails;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.pay.dao.PayDetailsDao;
import com.sqx.modules.pay.entity.PayClassify;
import com.sqx.modules.pay.entity.PayDetails;
import com.sqx.modules.pay.service.PayClassifyService;
import com.sqx.modules.iPay.enums.BusinessTypeEnum;
import com.sqx.modules.iPay.service.CallbackBusinessService;
import com.sqx.modules.vipDetails.service.IVipDetailsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * @author chengming
 * @since 2025/4/14
 *
 * 业务处理类
 */
@Slf4j
@Service
public class CallbackBusinessServiceImpl implements CallbackBusinessService {

    @Autowired
    private PayDetailsDao payDetailsDao;
    @Autowired
    private PayClassifyService payClassifyService;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private UserMoneyService userMoneyService;
    @Autowired
    private UserMoneyDetailsService userMoneyDetailsService;
    @Autowired
    private IVipDetailsService vipDetailsService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;

    @Override
    public void process(String orderNo, String tradeNo) {
        PayDetails payDetails = getPayDetailsByOrderNo(orderNo);
        if (Objects.isNull(payDetails)) {
            throw new SqxException("支付详情不存在");
        }

        if (0 != payDetails.getState()) {
            return;
        }

        if (Objects.equals(BusinessTypeEnum.RECHARGE.getCode(), payDetails.getType())) {
            rechargeBusiness(payDetails);
        } else if (Objects.equals(BusinessTypeEnum.VIP.getCode(), payDetails.getType())) {
            vipBusiness(payDetails);
        } else if (Objects.equals(BusinessTypeEnum.RECHARGE_COIN.getCode(), payDetails.getType())) {
            rechargeCoinBusiness(payDetails);
        } else {
            log.error("不支持的业务");
            throw new SqxException("不支持的业务");
        }

        updateSuccessPayDetail(orderNo, tradeNo);
    }

    /**
     * 充值金币业务
     * @param payDetails
     */
    private void rechargeCoinBusiness(PayDetails payDetails) {
        Long userId = payDetails.getUserId();
        String remark = payDetails.getRemark();
        //充值的金币数量
        Integer coinValue = Integer.valueOf(remark);
        //支付的钱
        BigDecimal rechargeCoin = BigDecimal.valueOf(payDetails.getMoney());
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

    private void saveUserMoneyDetails(Long userId, BigDecimal moeny, Integer coinValue) {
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

    /**
     * 会员业务
     * @param payDetails
     */
    private void vipBusiness(PayDetails payDetails) {
        vipDetailsService.vipCallback(payDetails.getUserId(), payDetails.getParentId(), payDetails.getClassify());
    }

    /**
     * 充值业务
     * @param payDetails
     */
    private void rechargeBusiness(PayDetails payDetails) {
        BigDecimal money = null;
        if (payDetails.getParentId() != null) {
            PayClassify payclassify = payClassifyService.getById(payDetails.getParentId());
            money = payclassify.getMoney();
        } else {
            BigDecimal rate = new BigDecimal(commonInfoService.findOne(1042).getValue());
            money = BigDecimal.valueOf(payDetails.getMoney()).multiply(rate);
        }

        userMoneyService.updateMoney(1, payDetails.getUserId(), money.doubleValue());

        UserMoneyDetails userMoneyDetails = new UserMoneyDetails();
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
    }

    private PayDetails getPayDetailsByOrderNo(String orderNo) {
        QueryWrapper<PayDetails> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(PayDetails::getOrderId, orderNo);

        return payDetailsDao.selectOne(queryWrapper);
    }

    /**
     * 订单成功 更新支付详情
     * @param orderNo
     * @param traceNo
     */
    private void updateSuccessPayDetail(String orderNo, String traceNo) {
        UpdateWrapper<PayDetails> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(PayDetails::getOrderId, orderNo)
                .set(PayDetails::getState, 1)
                .set(PayDetails::getPayTime, DateUtil.now())
                .set(PayDetails::getTradeNo, traceNo);

        payDetailsDao.update(new PayDetails(), updateWrapper);
    }

    @Override
    public void refund(String orderNo, String tradeNo) {

    }
}
