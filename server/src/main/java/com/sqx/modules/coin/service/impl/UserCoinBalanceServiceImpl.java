package com.sqx.modules.coin.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.common.eum.BusinessEnum;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.coin.dao.UserCoinBalanceDao;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 用户金币余额(UserCoinBalance)表服务实现类
 *
 * @author makejava
 * @since 2024-04-11 11:12:06
 */
@Service("userCoinBalanceService")
public class UserCoinBalanceServiceImpl extends ServiceImpl<UserCoinBalanceDao, UserCoinBalance> implements UserCoinBalanceService {

    @Resource
    private UserMoneyDetailsService userMoneyDetailsService;


    @Override
    public int insert(UserCoinBalance userCoinBalance) {
        int insert = baseMapper.insert(userCoinBalance);
        return insert;
    }

    @Override
    public UserCoinBalance queryByUserId(Long userId) {
        UserCoinBalance userCoinBalance = baseMapper.selectOne(new QueryWrapper<UserCoinBalance>().eq("user_id", userId));
        return userCoinBalance;
    }


    @Transactional
    @Override
    public Result editUserCoin(JSONObject params) {
        Long userId = params.getLong("userId");
        String type = params.getString("type");
        BigDecimal userCoin = params.getBigDecimal("userCoin");
        if (ObjectUtil.isEmpty(userId)){
            return Result.error("10038");
        }
        if (StringUtils.isEmpty(type)){
            return Result.error("10037");
        }
        if (ObjectUtil.isEmpty(userCoin)){
            //return Result.error("修改金额不可以为空不可以为空！");
            return Result.error("10036");
        }
        //查询出用户的金币余额
        UserCoinBalance userCoinBalance = baseMapper.queryUserBlanace(userId);
        if(ObjectUtil.isEmpty(userCoinBalance)){
            if (StringUtils.equals(type,"1")){
                UserCoinBalance userCoinBalance1 = new UserCoinBalance();
                userCoinBalance1.setUserId(userId);
                userCoinBalance1.setCoinBalance(userCoin);
                baseMapper.insert(userCoinBalance1);
                //String title="管理端增加用户金币";
                String title="10031";
                //String content="管理端增加用户金币:"+userCoin;
                String content="10032";
                userMoneyDetailsService.saveUserMoneyDetails(userId,title, new String[]{}, content, new String[]{String.valueOf(userCoin)}, userCoin,null, BusinessEnum.MONEY_DETAILS_RECHARGE.getCode(),BusinessEnum.MOENT_DTATILES_CLASSFIY_IN.getCode(),1);
                return Result.success();
            }else {
                //return Result.error("扣减金额大于用户余额，不允许提交！");
                return Result.error("10033");
            }
        }else {
            BigDecimal coinBalance = userCoinBalance.getCoinBalance();
            if (StringUtils.equals(type,"1")){
                //金额增加
                BigDecimal add = coinBalance.add(userCoin);
                userCoinBalance.setCoinBalance(add);
                baseMapper.updateById(userCoinBalance);
                String title="10031";
                //String title="管理端增加用户金币";
                //String content="管理端增加用户金币:"+userCoin;
                String content="10032";
                userMoneyDetailsService.saveUserMoneyDetails(userId,title, new String[]{}, content, new String[]{String.valueOf(userCoin)}, userCoin,null,BusinessEnum.MONEY_DETAILS_RECHARGE.getCode(),BusinessEnum.MOENT_DTATILES_CLASSFIY_IN.getCode(),1);
                return Result.success();
            }else {
                //金额减少
                int i = coinBalance.compareTo(userCoin);
                if (i==-1){
                    //return Result.error("扣减金额大于用户余额，不允许提交！");
                    return Result.error("10033");
                }
                BigDecimal subtract = coinBalance.subtract(userCoin);
                userCoinBalance.setCoinBalance(subtract);
                baseMapper.updateById(userCoinBalance);
                //String title="管理端减少用户金币";
                String title="10034";
                String content="10035";
                userMoneyDetailsService.saveUserMoneyDetails(userId,title,new String[]{}, content, new String[]{String.valueOf(userCoin)}, userCoin,null,BusinessEnum.MONEY_DETAILS_RECHARGE.getCode(),BusinessEnum.MOENT_DTATILES_CLASSFIY_OUT.getCode(),2);
                return Result.success();
            }
        }
    }

    @Override
    public Result queryCoinByUserId(Long userId) {
        UserCoinBalance userCoinBalance = baseMapper.selectOne(new QueryWrapper<UserCoinBalance>().eq("user_id", userId));
        if (ObjectUtil.isEmpty(userCoinBalance)){
            UserCoinBalance userCoinBalance1 = new UserCoinBalance();
            userCoinBalance1.setUserId(userId);
            userCoinBalance1.setCoinBalance(BigDecimal.ZERO);
             baseMapper.insert(userCoinBalance1);
            return Result.success().put("data",userCoinBalance1);
        }else {
            return Result.success().put("data",userCoinBalance);
        }
    }


    @Override
    public int addUserCoin(Long userId, Integer coinNum) {
        UserCoinBalance userCoinBalance = baseMapper.queryUserBlanace(userId);
        if (ObjectUtil.isEmpty(userCoinBalance)){
            UserCoinBalance userCoinBalance1 = new UserCoinBalance();
            userCoinBalance1.setUserId(userId);
            userCoinBalance1.setCoinBalance(BigDecimal.valueOf(coinNum));
            int insert = baseMapper.insert(userCoinBalance1);
            return insert;
        }else {
            BigDecimal coinBalance = userCoinBalance.getCoinBalance();
            BigDecimal addCoinNum = BigDecimal.valueOf(coinNum);
            BigDecimal add = coinBalance.add(addCoinNum);
            userCoinBalance.setCoinBalance(add);
            int i = baseMapper.updateById(userCoinBalance);
            return i;
        }
    }
}
