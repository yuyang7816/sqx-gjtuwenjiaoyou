package com.sqx.modules.coin.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.coin.entity.UserCoinBalance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户金币余额(UserCoinBalance)表数据库访问层
 *
 * @author makejava
 * @since 2024-04-11 11:12:06
 */
@Mapper
public interface UserCoinBalanceDao extends BaseMapper<UserCoinBalance> {

    UserCoinBalance queryUserBlanace(@Param("userId") Long userId);

}

