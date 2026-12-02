package com.sqx.modules.log.service;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.log.entity.SysLogErrorEntity;

import java.util.List;
import java.util.Map;

/**
 * 异常日志
 *
 * @author fang
 *
 */
public interface SysLogErrorService extends IService<SysLogErrorEntity> {

    Result page(JSONObject params);

    List<SysLogErrorEntity> list(Map<String, Object> params);

    void insertSysLogError(SysLogErrorEntity entity);

}