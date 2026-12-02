package com.sqx.modules.log.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.log.entity.SysLogErrorEntity;
import com.sqx.modules.log.entity.SysLogLoginEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 登录日志
 *
 * @author fang
 *
 */
@Mapper
public interface SysLogLoginDao extends BaseMapper<SysLogLoginEntity> {
    List<SysLogLoginEntity> queryAll(@Param("creatorName")String creatorName, @Param("ip")String ip,
                                     @Param("operation")Integer operation,@Param("status")Integer status);
}
