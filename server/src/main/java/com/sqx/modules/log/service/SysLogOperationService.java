package com.sqx.modules.log.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogOperationEntity;

import java.util.List;
import java.util.Map;

/**
 * 操作日志
 *
 * @author fang
 *
 */
public interface SysLogOperationService extends IService<SysLogOperationEntity> {

    Result page(JSONObject params);

    List<SysLogOperationEntity> list(Map<String, Object> params);

    void insertSysLog(SysLogOperationEntity entity);
}