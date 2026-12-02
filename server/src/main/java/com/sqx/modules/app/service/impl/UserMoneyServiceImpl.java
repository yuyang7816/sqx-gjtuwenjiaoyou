package com.sqx.modules.app.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.dao.UserDao;
import com.sqx.modules.app.dao.UserMoneyDao;
import com.sqx.modules.app.dao.UserMoneyDetailsDao;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.entity.UserMoney;
import com.sqx.modules.app.entity.dto.DistributionInfoDTO;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.app.service.UserMoneyService;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import com.sqx.modules.common.service.CommonInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;


@Service
@Slf4j
public class UserMoneyServiceImpl extends ServiceImpl<UserMoneyDao, UserMoney> implements UserMoneyService {
    @Autowired
    private UserMoneyDetailsDao userMoneyDetailsDao;
    @Autowired
    private UserMoneyDetailsService moneyDetailsService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private CommonInfoService commonInfoService;
    @Autowired
    private CoinTypeService coinTypeService;
    @Autowired
    private UserCoinBalanceService userCoinBalanceService;


    @Override
    public void updateMoney(int i, Long userId, double money) {
        baseMapper.updateMayMoney(i, userId, money);
    }

    @Override
    public UserMoney selectUserMoneyByUserId(Long userId) {
        UserMoney userMoney = baseMapper.selectOne(new QueryWrapper<UserMoney>().eq("user_id", userId));
        if (userMoney == null) {
            userMoney = new UserMoney();
            userMoney.setUserId(userId);
            userMoney.setMoney(BigDecimal.ZERO);
            baseMapper.updateById(userMoney);
        }
        return userMoney;
    }

    @Override
    public Double selectMyProfit(Long userId) {

        return userMoneyDetailsDao.selectMyProfit(userId);
    }


    @Override
    public Result profitDetailed(Long userId, IPage ipage) {
        //收益明细
        return null;
    }

    /**
     * 给用户上级分成
     *
     * @param money
     * @param userId 用户id
     * @param type   1用户购买会员 2用户发布次数 3缴纳店铺入驻费 4报名费
     */
    @Override
    public void rateParentUserMoney(BigDecimal money, Long userId, Integer type) {
        UserEntity userEntity = userService.getById(userId);
        BigDecimal oneRate = BigDecimal.ZERO;
        BigDecimal twoRate = BigDecimal.ZERO;
        //一级分佣
        UserEntity parentEntity = userService.getOne(new QueryWrapper<UserEntity>().eq("invitation_code", userEntity.getInviterCode()));
        if (parentEntity != null) {
            if (parentEntity.getZhiRate().compareTo(BigDecimal.ZERO) > 0) {
                oneRate = money.multiply(parentEntity.getZhiRate()).setScale(2, RoundingMode.HALF_UP);
                this.updateMoney(1, parentEntity.getUserId(), oneRate.doubleValue());
                moneyDetailsService.setParentMoneyDetails(userId, parentEntity.getUserId(), oneRate, 1, type);
                UserEntity parentParentEntity = userService.getOne(new QueryWrapper<UserEntity>().eq("invitation_code", parentEntity.getInviterCode()));
                //二级分佣
                if (parentParentEntity != null) {
                    if (parentParentEntity.getFeiRate().compareTo(BigDecimal.ZERO) > 0) {
                        twoRate = money.multiply(parentParentEntity.getFeiRate()).setScale(2, RoundingMode.HALF_UP);
                        this.updateMoney(1, parentParentEntity.getUserId(), twoRate.doubleValue());
                        moneyDetailsService.setParentMoneyDetails(userId, parentParentEntity.getUserId(), twoRate, 2, type);
                    }
                }
            }

        }


    }


    @Override
    public DistributionInfoDTO divideMoneyByRate(BigDecimal money, Long userId, Integer type) {
        UserEntity userEntity = userService.getById(userId);
        BigDecimal oneRate = BigDecimal.ZERO;
        BigDecimal twoRate = BigDecimal.ZERO;
        BigDecimal cityRate = BigDecimal.ZERO;
        //一级分佣
        UserEntity parentEntity = userService.getOne(new QueryWrapper<UserEntity>().eq("invitation_code", userEntity.getInviterCode()));
        if (parentEntity != null) {
            DistributionInfoDTO distributionInfoDTO = new DistributionInfoDTO();
            if (parentEntity.getZhiRate().compareTo(BigDecimal.ZERO) > 0) {
                oneRate = money.multiply(parentEntity.getZhiRate()).setScale(2, RoundingMode.HALF_UP);
                this.updateMoney(1, parentEntity.getUserId(), oneRate.doubleValue());
                moneyDetailsService.setParentMoneyDetails(userId, parentEntity.getUserId(), oneRate, 1, type);
                UserEntity parentParentEntity = userService.getOne(new QueryWrapper<UserEntity>().eq("invitation_code", parentEntity.getInviterCode()));
                distributionInfoDTO.setFirstUserId(parentEntity.getUserId());
                distributionInfoDTO.setFirstIncom(oneRate);
                distributionInfoDTO.setFirstUserName(parentEntity.getUserName());
                //二级分佣
                if (parentParentEntity != null) {
                    if (parentParentEntity.getFeiRate().compareTo(BigDecimal.ZERO) > 0) {
                        twoRate = money.multiply(parentParentEntity.getFeiRate()).setScale(2, RoundingMode.HALF_UP);
                        this.updateMoney(1, parentParentEntity.getUserId(), twoRate.doubleValue());
                        moneyDetailsService.setParentMoneyDetails(userId, parentParentEntity.getUserId(), twoRate, 2, type);
                        distributionInfoDTO.setSecondUserId(parentParentEntity.getUserId());
                        distributionInfoDTO.setSecondIncom(twoRate);
                        distributionInfoDTO.setSecondUserName(parentParentEntity.getUserName());
                    }
                }
            }
            BigDecimal platFormMoney = money.subtract(oneRate).subtract(twoRate).subtract(cityRate);
            distributionInfoDTO.setPlatformIncom(platFormMoney);
            return distributionInfoDTO;
        }
        return null;
    }

    @Override
    public BigDecimal sumRateMoney(Long userId, Integer type) {
        return baseMapper.sumRateMoney(userId,type);


    }


    @Transactional
    @Override
    public Result buyCoin(Long userId, JSONObject params) {
        Integer coinId = params.getInteger("coinId");
        if (ObjectUtil.isNull(coinId)){
            BigDecimal otherCoin = params.getBigDecimal("otherCoin");
            if (ObjectUtil.isEmpty(otherCoin)){
                return Result.error("10026");
            }
            //RMB和金币转换比例
            String value = commonInfoService.findOne(949).getValue();
            BigDecimal bigDecimal = new BigDecimal(value);
            //本次充值的金币数量
            BigDecimal coinNum = otherCoin.divide(bigDecimal, 0, BigDecimal.ROUND_HALF_UP);
            Result result = checkAndEditBalance(userId, otherCoin, coinNum.intValue());
            return result;
        }else {
            CoinType coinType = coinTypeService.getById(coinId);
            if (ObjectUtil.isEmpty(coinType)){
                return Result.error("10027");
            }else {
                //面币金额
                BigDecimal price = coinType.getPrice();
                //面币数量
                Integer coinValue = coinType.getCoinValue();
                Result result = checkAndEditBalance(userId, price, coinValue);
                return result;
            }
        }
    }

    public Result checkAndEditBalance(Long userId,BigDecimal price,Integer coinNum){
        UserMoney userMoney = baseMapper.selectOne(new QueryWrapper<UserMoney>().eq("user_id", userId));
        if (ObjectUtil.isEmpty(userMoney)){
            return Result.error("10028");
        }else {
            BigDecimal money = userMoney.getMoney();
            int i = money.compareTo(price);
            if (i<0){
                return Result.error("10028");
            }else {
                //扣减余额 增加面币 增加记录
                //剩余余额
                BigDecimal subtract = money.subtract(price);
                userMoney.setMoney(subtract);
                baseMapper.updateById(userMoney);
                userCoinBalanceService.addUserCoin(userId,coinNum);
                String title="10029";
                //String content="收益余额支付"+price+"元，购买面币"+coinNum+"个";
                String content="10030";
                //钱包明细
                moneyDetailsService.saveUserMoneyDetails(userId,title, new String[]{}, content, new String[]{String.valueOf(price), String.valueOf(coinNum)}, price,null,2,4,2);
                //金币充值明细
                moneyDetailsService.saveUserMoneyDetailsCoin(userId,title, new String[]{}, content, new String[]{String.valueOf(price), String.valueOf(coinNum)}, price,null,1,5,1,coinNum);
                return Result.success();
            }
        }
    }



}
