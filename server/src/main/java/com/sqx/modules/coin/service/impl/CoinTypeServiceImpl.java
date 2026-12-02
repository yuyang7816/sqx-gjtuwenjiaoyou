package com.sqx.modules.coin.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sqx.common.utils.Result;
import com.sqx.modules.app.service.UserMoneyDetailsService;
import com.sqx.modules.coin.dao.CoinTypeDao;
import com.sqx.modules.coin.entity.CoinType;
import com.sqx.modules.coin.entity.UserCoinBalance;
import com.sqx.modules.coin.service.CoinTypeService;
import com.sqx.modules.coin.service.UserCoinBalanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 金币金额类型表(CoinType)表服务实现类
 *
 * @author makejava
 * @since 2024-04-10 20:54:07
 */
@Slf4j
@Service()
public class CoinTypeServiceImpl extends ServiceImpl<CoinTypeDao, CoinType> implements CoinTypeService {
    @Resource
    private CoinTypeDao coinTypeDao;

    @Resource
    private UserMoneyDetailsService userMoneyDetailsService;
    @Resource
    private UserCoinBalanceService coinBalanceService;

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    @Override
    public CoinType queryById(Integer id) {
        return this.coinTypeDao.queryById(id);
    }

    /**
     * 分页查询
     *
     * @param coinType 筛选条件
     * @return 查询结果
     */
    @Override
    public Result queryByPage(JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isNull(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isNull(pageSize)){
            return Result.error("10025");
            //return Result.error("pageSize不可以为空！");
        }
        PageHelper.startPage(pageNum,pageSize);
        List<CoinType> coinTypes = coinTypeDao.queryAll(params.getString("coinStatus"));
        PageInfo<CoinType> coinTypePageInfo = new PageInfo<>(coinTypes);
        return Result.success().put("data",coinTypePageInfo);
    }

    /**
     * 新增数据
     *
     * @param coinType 实例对象
     * @return 实例对象
     */
    @Override
    public Result insert(CoinType coinType) {
        coinType.setCreateTime(LocalDateTime.now());
        this.coinTypeDao.insert(coinType);
        return Result.success();
    }

    /**
     * 修改数据
     *
     * @param coinType 实例对象
     * @return 实例对象
     */
    @Override
    public Result update(CoinType coinType) {
        coinType.setUpdateTime(LocalDateTime.now());
        coinTypeDao.updateById(coinType);
        return Result.success();
    }

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    @Override
    public Result deleteById(Integer id) {
        int i = coinTypeDao.deleteById(id);
        if (i>0){
            return Result.success();
        }else {
            //return Result.error("删除失败，请联系管理员！");
            return Result.error("10158");
        }
    }


    @Override
    public Result appQuery() {
        List<CoinType> coinTypes = coinTypeDao.appQuery();
        return Result.success().put("data",coinTypes);
    }

    //类型1充值 2.提现 3赠送礼物 4 接受礼物
    private static final Integer DETAILS_TYPE_1=1;
    private static final Integer DETAILS_TYPE_3=3;
    //状态 1待支付 2已到账 3取消
    private static final Integer DETAILS_STATE_2=2;
    /**
     * 查询充值记录
     * @return
     */
    @Override
    public Result queryRecharge(Long userId, JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isEmpty(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        String languageType = params.getString("languageType");
        List<Map<String, Object>> maps = userMoneyDetailsService.queryUserRechargeRecode(userId, 1, 2,5, languageType);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    /**
     * 礼物赠送记录
     * @param userId
     * @return
     */
    @Override
    public Result querySendGiftRecord(Long userId,JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isEmpty(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isEmpty(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        String languageType = params.getString("languageType");
        List<Map<String, Object>> maps = userMoneyDetailsService.queryUserRechargeRecode(userId, null, null,6, languageType);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    @Override
    public Result coinRecord(JSONObject params) {
        Integer pageNum = params.getInteger("pageNum");
        Integer pageSize = params.getInteger("pageSize");
        if (ObjectUtil.isNull(pageNum)){
            //return Result.error("pageNum不可以为空！");
            return Result.error("10024");
        }
        if (ObjectUtil.isNull(pageSize)){
            //return Result.error("pageSize不可以为空！");
            return Result.error("10025");
        }
        PageHelper.startPage(pageNum,pageSize);
        String languageType = params.getString("languageType");
        List<Map<String, Object>> maps = userMoneyDetailsService.queryCoinRecord(params.getLong("userId"), params.getString("userName"),
                params.getString("phone"), params.getInteger("type"), params.getString("startTime"), params.getString("endTime"), languageType);
        PageInfo<Map<String, Object>> mapPageInfo = new PageInfo<>(maps);
        return Result.success().put("data",mapPageInfo);
    }

    @Override
    public Result querUserBlanace(Long userId) {
        UserCoinBalance userCoinBalance = coinBalanceService.queryByUserId(userId);
        if (ObjectUtil.isNull(userCoinBalance)){
            UserCoinBalance userCoinBalance1 = new UserCoinBalance();
            userCoinBalance1.setUserId(userId);
            userCoinBalance1.setCoinBalance(BigDecimal.ZERO);
            coinBalanceService.save(userCoinBalance1);
            return Result.success().put("data",userCoinBalance1);
        }
        return Result.success().put("data",userCoinBalance);
    }
}
