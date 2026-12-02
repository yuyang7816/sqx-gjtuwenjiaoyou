package com.sqx.modules.log.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.modules.log.entity.SysLogOperationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 操作日志
 *
 * @author fang
 *
 */
@Mapper
public interface SysLogOperationDao extends BaseMapper<SysLogOperationEntity> {

    List<Map<String, Object>> queryByParams(@Param("userName")String userName,@Param("ip")String ip,@Param("status")Integer status,
                                            @Param("userId")Long userId, @Param("userType")String userTyoe);
	
}
