package com.sqx.modules.coin.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.coin.entity.CoinType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 金币金额类型表(CoinType)表数据库访问层
 *
 * @author makejava
 * @since 2024-04-10 20:54:07
 */
@Mapper
public interface CoinTypeDao extends BaseMapper<CoinType> {

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    CoinType queryById(Integer id);

    /**
     * 查询指定行数据
     *
     * @param coinType 查询条件
     * @param pageable         分页对象
     * @return 对象列表
     */
    List<CoinType> queryAll(@Param("coinStatus")String coinStatus);

    /**
     * 统计总行数
     *
     * @param coinType 查询条件
     * @return 总行数
     */
    long count(CoinType coinType);



    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<CoinType> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<CoinType> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<CoinType> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<CoinType> entities);

    /**
     * 修改数据
     *
     * @param coinType 实例对象
     * @return 影响行数
     */
    int update(CoinType coinType);

    /**
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 影响行数
     */
    int deleteById(Integer id);


    List<CoinType> appQuery();



}

