package com.sqx.modules.coin.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.coin.entity.CoinType;

/**
 * 金币金额类型表(CoinType)表服务接口
 *
 * @author makejava
 * @since 2024-04-10 20:54:07
 */
public interface CoinTypeService extends IService<CoinType> {

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    CoinType queryById(Integer id);

    /**
     * 分页查询
     *
     * @param coinType 筛选条件
     * @param pageRequest      分页对象
     * @return 查询结果
     */
    Result queryByPage(JSONObject params);

    /**
     * 新增数据
     *
     * @param coinType 实例对象
     * @return 实例对象
     */
    Result insert(CoinType coinType);

    /**
     * 修改数据
     *
     * @param coinType 实例对象
     * @return 实例对象
     */
    Result update(CoinType coinType);

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    Result deleteById(Integer id);


    Result appQuery();


    /**
     * app充值记录查询
     * @param userId
     * @return
     */
    Result queryRecharge(Long userId, JSONObject params);

    /**
     * 礼物赠送记录
     * @param userId
     * @return
     */
    Result querySendGiftRecord(Long userId,JSONObject params);


    Result coinRecord(JSONObject params);

    Result querUserBlanace(Long userId);


}
