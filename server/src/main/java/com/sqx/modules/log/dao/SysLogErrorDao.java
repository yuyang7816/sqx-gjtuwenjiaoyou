package com.sqx.modules.log.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.log.entity.SysLogErrorEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 异常日志
 *
 * @author fang
 *
 */
@Mapper
public interface SysLogErrorDao extends BaseMapper<SysLogErrorEntity> {

    List<SysLogErrorEntity> queryAll(@Param("method")String method,@Param("ip")String ip,@Param("uri")String url);
}
